<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

$user = require_login();
$pageTitle = 'Orders — Digital Printing System';
$orders = $orderRepository->getRecentOrders(100);

include __DIR__ . '/partials/header.php';
?>

<div class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-center gap-3 mb-4">
    <div>
        <h1 class="h2 fw-bold mb-1">Printing Orders</h1>
        <p class="text-muted mb-0">Open an order to update its status or record a payment.</p>
    </div>
    <a href="/order.php" class="btn btn-warning btn-block-mobile">Create Order</a>
</div>

<div class="table-card card">
    <div class="card-body p-4">
        <div class="table-responsive">
            <table class="table align-middle">
                <thead>
                <tr>
                    <th>Order</th>
                    <th>Customer</th>
                    <th>Service</th>
                    <th class="text-end">Qty</th>
                    <th class="text-end">Total</th>
                    <th class="text-end">Balance</th>
                    <th>Status</th>
                    <th>Date</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <?php if ($orders === []): ?>
                    <tr><td colspan="9" class="text-center text-muted py-4">No orders have been recorded yet.</td></tr>
                <?php endif; ?>
                <?php foreach ($orders as $order): ?>
                    <tr>
                        <td>#<?= e($order['id']) ?></td>
                        <td><?= e($order['customer_name']) ?></td>
                        <td>
                            <?= e($order['service_name']) ?>
                            <div class="small text-muted"><?= e($order['print_name']) ?> / <?= e($order['size_name']) ?></div>
                        </td>
                        <td class="text-end"><?= e($order['quantity']) ?></td>
                        <td class="text-end"><?= e(money($order['total_amount'])) ?></td>
                        <td class="text-end"><?= e(money($order['balance'])) ?></td>
                        <td><span class="badge status-badge status-<?= e($order['status']) ?>"><?= e($order['status']) ?></span></td>
                        <td class="small text-muted"><?= e($order['created_at']) ?></td>
                        <td><a class="btn btn-sm btn-outline-primary" href="/order_view.php?id=<?= e($order['id']) ?>">Open</a></td>
                    </tr>
                <?php endforeach; ?>
                </tbody>
            </table>
        </div>
    </div>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
