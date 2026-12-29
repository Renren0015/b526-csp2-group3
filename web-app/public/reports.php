<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

require_admin();
$pageTitle = 'Sales and Profit Report — Digital Printing System';
$stats = $orderRepository->getDashboardStats();
$orders = $orderRepository->getRecentOrders(100);

include __DIR__ . '/partials/header.php';
?>

<div class="mb-4">
    <h1 class="h2 fw-bold mb-1">Sales and Profit Report</h1>
    <p class="text-muted mb-0">Admin-only summary based on the local SQLite order, payment, price, and cost records.</p>
</div>

<section class="row g-3 mb-4">
    <div class="col-sm-6 col-xl-2">
        <div class="stat-card p-3"><div class="stat-label">Orders</div><div class="stat-value"><?= e($stats['total_orders']) ?></div></div>
    </div>
    <div class="col-sm-6 col-xl-2">
        <div class="stat-card p-3"><div class="stat-label">Sales</div><div class="stat-value fs-4"><?= e(money($stats['total_sales'])) ?></div></div>
    </div>
    <div class="col-sm-6 col-xl-2">
        <div class="stat-card p-3"><div class="stat-label">Collected</div><div class="stat-value fs-4"><?= e(money($stats['payments_collected'])) ?></div></div>
    </div>
    <div class="col-sm-6 col-xl-2">
        <div class="stat-card p-3"><div class="stat-label">Balance</div><div class="stat-value fs-4"><?= e(money($stats['unpaid_balance'])) ?></div></div>
    </div>
    <div class="col-sm-6 col-xl-2">
        <div class="stat-card p-3"><div class="stat-label">Cost</div><div class="stat-value fs-4"><?= e(money($stats['estimated_cost'])) ?></div></div>
    </div>
    <div class="col-sm-6 col-xl-2">
        <div class="stat-card p-3"><div class="stat-label">Profit</div><div class="stat-value fs-4"><?= e(money($stats['estimated_profit'])) ?></div></div>
    </div>
</section>

<div class="table-card card">
    <div class="card-body p-4">
        <h2 class="h5 fw-bold mb-3">Order breakdown</h2>
        <div class="table-responsive">
            <table class="table align-middle">
                <thead>
                <tr>
                    <th>Order</th>
                    <th>Customer</th>
                    <th>Item</th>
                    <th class="text-end">Sales</th>
                    <th class="text-end">Balance</th>
                    <th>Status</th>
                </tr>
                </thead>
                <tbody>
                <?php if ($orders === []): ?>
                    <tr><td colspan="6" class="text-center text-muted py-4">No orders available for reporting.</td></tr>
                <?php endif; ?>
                <?php foreach ($orders as $order): ?>
                    <tr>
                        <td>#<?= e($order['id']) ?></td>
                        <td><?= e($order['customer_name']) ?></td>
                        <td><?= e($order['service_name']) ?> × <?= e($order['quantity']) ?></td>
                        <td class="text-end"><?= e(money($order['total_amount'])) ?></td>
                        <td class="text-end"><?= e(money($order['balance'])) ?></td>
                        <td><span class="badge status-badge status-<?= e($order['status']) ?>"><?= e($order['status']) ?></span></td>
                    </tr>
                <?php endforeach; ?>
                </tbody>
            </table>
        </div>
    </div>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
