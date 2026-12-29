<?php

declare(strict_types=1);

final class OrderRepository
{
    public const STATUSES = ['PENDING', 'PRINTING', 'READY', 'CLAIMED'];
    public const OPTION_TYPES = ['SIZE', 'MATERIAL', 'PRINT_TYPE'];

    public function __construct(private PDO $pdo)
    {
    }

    public function getServices(): array
    {
        return $this->pdo->query(
            'SELECT id, name, base_price, base_cost
             FROM services
             ORDER BY id ASC'
        )->fetchAll();
    }

    public function findService(int $serviceId): ?array
    {
        $statement = $this->pdo->prepare(
            'SELECT id, name, base_price, base_cost
             FROM services
             WHERE id = :id'
        );
        $statement->execute([':id' => $serviceId]);
        $service = $statement->fetch();
        return $service === false ? null : $service;
    }

    public function createService(string $name, float $basePrice, float $baseCost): void
    {
        $statement = $this->pdo->prepare(
            'INSERT INTO services (name, base_price, base_cost)
             VALUES (:name, :base_price, :base_cost)'
        );
        $statement->execute([
            ':name' => $name,
            ':base_price' => $basePrice,
            ':base_cost' => $baseCost,
        ]);
    }

    public function updateService(int $id, string $name, float $basePrice, float $baseCost): void
    {
        $statement = $this->pdo->prepare(
            'UPDATE services
             SET name = :name, base_price = :base_price, base_cost = :base_cost
             WHERE id = :id'
        );
        $statement->execute([
            ':id' => $id,
            ':name' => $name,
            ':base_price' => $basePrice,
            ':base_cost' => $baseCost,
        ]);
    }

    public function deleteService(int $id): bool
    {
        $statement = $this->pdo->prepare('DELETE FROM services WHERE id = :id');
        $statement->execute([':id' => $id]);
        return $statement->rowCount() > 0;
    }

    public function getServiceOptions(?int $serviceId = null): array
    {
        $sql = 'SELECT id, service_id, option_type, name, add_price, add_cost
                FROM service_options';
        if ($serviceId !== null) {
            $sql .= ' WHERE service_id = :service_id';
        }
        $sql .= ' ORDER BY service_id ASC,
                  CASE option_type
                    WHEN \'SIZE\' THEN 1
                    WHEN \'MATERIAL\' THEN 2
                    ELSE 3
                  END,
                  id ASC';

        $statement = $this->pdo->prepare($sql);
        if ($serviceId !== null) {
            $statement->bindValue(':service_id', $serviceId, PDO::PARAM_INT);
        }
        $statement->execute();
        return $statement->fetchAll();
    }

    public function findOption(int $optionId): ?array
    {
        $statement = $this->pdo->prepare(
            'SELECT id, service_id, option_type, name, add_price, add_cost
             FROM service_options
             WHERE id = :id'
        );
        $statement->execute([':id' => $optionId]);
        $option = $statement->fetch();
        return $option === false ? null : $option;
    }

    public function createServiceOption(
        int $serviceId,
        string $optionType,
        string $name,
        float $addPrice,
        float $addCost
    ): void {
        $statement = $this->pdo->prepare(
            'INSERT INTO service_options (service_id, option_type, name, add_price, add_cost)
             VALUES (:service_id, :option_type, :name, :add_price, :add_cost)'
        );
        $statement->execute([
            ':service_id' => $serviceId,
            ':option_type' => $optionType,
            ':name' => $name,
            ':add_price' => $addPrice,
            ':add_cost' => $addCost,
        ]);
    }

    public function updateServiceOption(
        int $id,
        string $optionType,
        string $name,
        float $addPrice,
        float $addCost
    ): void {
        $statement = $this->pdo->prepare(
            'UPDATE service_options
             SET option_type = :option_type,
                 name = :name,
                 add_price = :add_price,
                 add_cost = :add_cost
             WHERE id = :id'
        );
        $statement->execute([
            ':id' => $id,
            ':option_type' => $optionType,
            ':name' => $name,
            ':add_price' => $addPrice,
            ':add_cost' => $addCost,
        ]);
    }

    public function deleteServiceOption(int $id): bool
    {
        $statement = $this->pdo->prepare('DELETE FROM service_options WHERE id = :id');
        $statement->execute([':id' => $id]);
        return $statement->rowCount() > 0;
    }

    public function getDefaultStaffUserId(): int
    {
        $staffId = $this->pdo->query(
            'SELECT id FROM users
             WHERE username = \'staff01\'
             LIMIT 1'
        )->fetchColumn();

        if ($staffId !== false) {
            return (int) $staffId;
        }

        $fallbackId = $this->pdo->query('SELECT id FROM users ORDER BY id ASC LIMIT 1')->fetchColumn();
        if ($fallbackId === false) {
            throw new RuntimeException('No user account exists for encoding public web orders.');
        }
        return (int) $fallbackId;
    }

    public function createOrder(
        string $customerName,
        string $contactNumber,
        int $serviceId,
        int $sizeOptionId,
        int $materialOptionId,
        int $printOptionId,
        int $quantity,
        float $downPayment,
        int $userId
    ): array {
        if ($quantity < 1 || $quantity > 100000) {
            throw new InvalidArgumentException('Quantity must be from 1 to 100000.');
        }
        if ($downPayment < 0) {
            throw new InvalidArgumentException('Down payment cannot be negative.');
        }

        $service = $this->findService($serviceId);
        $size = $this->findOption($sizeOptionId);
        $material = $this->findOption($materialOptionId);
        $printType = $this->findOption($printOptionId);

        if ($service === null
            || !$this->optionMatches($size, $serviceId, 'SIZE')
            || !$this->optionMatches($material, $serviceId, 'MATERIAL')
            || !$this->optionMatches($printType, $serviceId, 'PRINT_TYPE')) {
            throw new InvalidArgumentException('The selected service and options do not match.');
        }

        $unitPrice = round(
            (float) $service['base_price']
            + (float) $size['add_price']
            + (float) $material['add_price']
            + (float) $printType['add_price'],
            2
        );
        $unitCost = round(
            (float) $service['base_cost']
            + (float) $size['add_cost']
            + (float) $material['add_cost']
            + (float) $printType['add_cost'],
            2
        );
        $totalAmount = round($unitPrice * $quantity, 2);

        if ($downPayment > $totalAmount + 0.009) {
            throw new InvalidArgumentException('Down payment cannot be greater than the total amount.');
        }

        $this->pdo->beginTransaction();
        try {
            $customerStatement = $this->pdo->prepare(
                'INSERT INTO customers (name, contact_number)
                 VALUES (:name, :contact_number)'
            );
            $customerStatement->execute([
                ':name' => $customerName,
                ':contact_number' => $contactNumber,
            ]);
            $customerId = (int) $this->pdo->lastInsertId();

            $orderStatement = $this->pdo->prepare(
                'INSERT INTO orders
                    (customer_id, user_id, service_id, size_option_id, material_option_id, print_option_id,
                     quantity, unit_price, unit_cost, total_amount, status)
                 VALUES
                    (:customer_id, :user_id, :service_id, :size_option_id, :material_option_id, :print_option_id,
                     :quantity, :unit_price, :unit_cost, :total_amount, \'PENDING\')'
            );
            $orderStatement->execute([
                ':customer_id' => $customerId,
                ':user_id' => $userId,
                ':service_id' => $serviceId,
                ':size_option_id' => $sizeOptionId,
                ':material_option_id' => $materialOptionId,
                ':print_option_id' => $printOptionId,
                ':quantity' => $quantity,
                ':unit_price' => $unitPrice,
                ':unit_cost' => $unitCost,
                ':total_amount' => $totalAmount,
            ]);
            $orderId = (int) $this->pdo->lastInsertId();

            if ($downPayment > 0) {
                $paymentStatement = $this->pdo->prepare(
                    'INSERT INTO payments (order_id, user_id, amount)
                     VALUES (:order_id, :user_id, :amount)'
                );
                $paymentStatement->execute([
                    ':order_id' => $orderId,
                    ':user_id' => $userId,
                    ':amount' => $downPayment,
                ]);
            }

            $this->pdo->commit();
            return [
                'order_id' => $orderId,
                'total_amount' => $totalAmount,
                'balance' => round($totalAmount - $downPayment, 2),
            ];
        } catch (Throwable $exception) {
            $this->pdo->rollBack();
            throw $exception;
        }
    }

    public function getRecentOrders(int $limit = 8): array
    {
        $statement = $this->pdo->prepare(
            'SELECT
                o.id,
                c.name AS customer_name,
                s.name AS service_name,
                size_opt.name AS size_name,
                material_opt.name AS material_name,
                print_opt.name AS print_name,
                u.username AS staff_username,
                o.quantity,
                o.total_amount,
                o.status,
                o.created_at,
                (SELECT COALESCE(SUM(p.amount), 0) FROM payments p WHERE p.order_id = o.id) AS paid_amount,
                o.total_amount - (SELECT COALESCE(SUM(p.amount), 0) FROM payments p WHERE p.order_id = o.id) AS balance
             FROM orders o
             JOIN customers c ON c.id = o.customer_id
             JOIN services s ON s.id = o.service_id
             JOIN service_options size_opt ON size_opt.id = o.size_option_id
             JOIN service_options material_opt ON material_opt.id = o.material_option_id
             JOIN service_options print_opt ON print_opt.id = o.print_option_id
             JOIN users u ON u.id = o.user_id
             ORDER BY o.id DESC
             LIMIT :limit'
        );
        $statement->bindValue(':limit', $limit, PDO::PARAM_INT);
        $statement->execute();
        return $statement->fetchAll();
    }

    public function findOrder(int $orderId): ?array
    {
        $statement = $this->pdo->prepare(
            'SELECT
                o.*,
                c.name AS customer_name,
                c.contact_number,
                s.name AS service_name,
                size_opt.name AS size_name,
                material_opt.name AS material_name,
                print_opt.name AS print_name,
                u.username AS staff_username,
                (SELECT COALESCE(SUM(p.amount), 0) FROM payments p WHERE p.order_id = o.id) AS paid_amount,
                o.total_amount - (SELECT COALESCE(SUM(p.amount), 0) FROM payments p WHERE p.order_id = o.id) AS balance
             FROM orders o
             JOIN customers c ON c.id = o.customer_id
             JOIN services s ON s.id = o.service_id
             JOIN service_options size_opt ON size_opt.id = o.size_option_id
             JOIN service_options material_opt ON material_opt.id = o.material_option_id
             JOIN service_options print_opt ON print_opt.id = o.print_option_id
             JOIN users u ON u.id = o.user_id
             WHERE o.id = :id'
        );
        $statement->execute([':id' => $orderId]);
        $order = $statement->fetch();
        return $order === false ? null : $order;
    }

    public function updateOrderStatus(int $orderId, string $status): void
    {
        if (!in_array($status, self::STATUSES, true)) {
            throw new InvalidArgumentException('Invalid order status.');
        }

        $order = $this->findOrder($orderId);
        if ($order === null) {
            throw new InvalidArgumentException('Order was not found.');
        }
        if ($order['status'] === 'CLAIMED') {
            throw new InvalidArgumentException('A claimed order is completed and can no longer change status.');
        }
        if ($status === 'CLAIMED' && (float) $order['balance'] > 0.009) {
            throw new InvalidArgumentException('An order cannot be claimed while it still has a balance.');
        }

        $statement = $this->pdo->prepare('UPDATE orders SET status = :status WHERE id = :id');
        $statement->execute([':status' => $status, ':id' => $orderId]);
    }

    public function addPayment(int $orderId, float $amount, int $userId): array
    {
        $this->pdo->beginTransaction();
        try {
            $orderStatement = $this->pdo->prepare(
                'SELECT
                    o.id,
                    o.total_amount,
                    o.status,
                    (SELECT COALESCE(SUM(p.amount), 0) FROM payments p WHERE p.order_id = o.id) AS paid_amount,
                    o.total_amount - (SELECT COALESCE(SUM(p.amount), 0) FROM payments p WHERE p.order_id = o.id) AS balance
                 FROM orders o
                 WHERE o.id = :id'
            );
            $orderStatement->execute([':id' => $orderId]);
            $order = $orderStatement->fetch();

            if ($order === false) {
                throw new InvalidArgumentException('Order was not found.');
            }
            if ($order['status'] === 'CLAIMED') {
                throw new InvalidArgumentException('Payments for a claimed order can no longer be changed.');
            }

            $currentBalance = round((float) $order['balance'], 2);
            if ($amount <= 0) {
                throw new InvalidArgumentException('Payment must be greater than zero.');
            }
            if ($amount > $currentBalance + 0.009) {
                throw new InvalidArgumentException('Payment cannot be greater than the remaining balance.');
            }

            $paymentStatement = $this->pdo->prepare(
                'INSERT INTO payments (order_id, user_id, amount)
                 VALUES (:order_id, :user_id, :amount)'
            );
            $paymentStatement->execute([
                ':order_id' => $orderId,
                ':user_id' => $userId,
                ':amount' => $amount,
            ]);

            $newBalance = round($currentBalance - $amount, 2);
            $this->pdo->commit();
            return ['new_balance' => $newBalance];
        } catch (Throwable $exception) {
            $this->pdo->rollBack();
            throw $exception;
        }
    }

    public function getPaymentsForOrder(int $orderId): array
    {
        $statement = $this->pdo->prepare(
            'SELECT p.id, p.amount, p.paid_at, u.username AS staff_username
             FROM payments p
             JOIN users u ON u.id = p.user_id
             WHERE p.order_id = :order_id
             ORDER BY p.id ASC'
        );
        $statement->execute([':order_id' => $orderId]);
        return $statement->fetchAll();
    }

    public function getDashboardStats(): array
    {
        $orderStats = $this->pdo->query(
            'SELECT
                COUNT(*) AS total_orders,
                COALESCE(SUM(total_amount), 0) AS total_sales,
                COALESCE(SUM(unit_cost * quantity), 0) AS estimated_cost
             FROM orders'
        )->fetch();

        $paymentsCollected = (float) $this->pdo->query('SELECT COALESCE(SUM(amount), 0) FROM payments')->fetchColumn();
        $totalSales = (float) $orderStats['total_sales'];
        $estimatedCost = (float) $orderStats['estimated_cost'];

        return [
            'total_orders' => (int) $orderStats['total_orders'],
            'total_sales' => $totalSales,
            'payments_collected' => $paymentsCollected,
            'unpaid_balance' => round($totalSales - $paymentsCollected, 2),
            'estimated_cost' => $estimatedCost,
            'estimated_profit' => round($totalSales - $estimatedCost, 2),
        ];
    }

    private function optionMatches(?array $option, int $serviceId, string $type): bool
    {
        return $option !== null
            && (int) $option['service_id'] === $serviceId
            && $option['option_type'] === $type;
    }
}
