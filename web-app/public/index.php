<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

$pageTitle = 'Digital Printing Order and Costing System';
$user = current_user();
$stats = $orderRepository->getDashboardStats();
$recentOrders = $user !== null ? $orderRepository->getRecentOrders(5) : [];

include __DIR__ . '/partials/header.php';
?>

<?php if ($user === null): ?>
    <section class="hero-section p-4 p-lg-5 mb-4">
        <div class="hero-content row align-items-center g-4">
            <div class="col-lg-8">
                <span class="hero-badge mb-3">Local responsive web prototype</span>
                <h1 class="display-5 fw-bold mb-3">Digital Printing Order and Costing System</h1>
                <p class="lead mb-4">
                    Record printing orders, validate customer details, compute totals and balances,
                    and let staff or the owner monitor transactions from one responsive website.
                </p>
                <div class="d-flex flex-column flex-sm-row gap-2">
                    <a class="btn btn-warning btn-lg btn-block-mobile" href="/order.php">Create an Order</a>
                    <a class="btn btn-outline-light btn-lg btn-block-mobile" href="/login.php">Staff Login</a>
                </div>
            </div>
            <div class="col-lg-4">
                <div class="bg-white text-dark rounded-4 p-4 shadow-lg">
                    <div class="small text-uppercase fw-bold text-muted mb-2">Sample computation</div>
                    <div class="calculation-row"><span>10 T-shirts</span><strong>10 × PHP 200</strong></div>
                    <div class="calculation-row"><span>Total</span><strong>PHP 2,000.00</strong></div>
                    <div class="calculation-row"><span>Down payment</span><strong>PHP 1,000.00</strong></div>
                    <hr>
                    <div class="calculation-row fs-5"><span>Balance</span><strong>PHP 1,000.00</strong></div>
                </div>
            </div>
        </div>
    </section>

    <section class="row g-3 mb-4">
        <div class="col-md-4">
            <div class="feature-card h-100 p-4">
                <div class="feature-icon mb-3">01</div>
                <h2 class="h5">Validated order form</h2>
                <p class="text-muted mb-0">HTML, JavaScript, Bootstrap, and PHP validation work together to prevent incomplete or invalid orders.</p>
            </div>
        </div>
        <div class="col-md-4">
            <div class="feature-card h-100 p-4">
                <div class="feature-icon mb-3">02</div>
                <h2 class="h5">Automatic costing</h2>
                <p class="text-muted mb-0">Unit price, total amount, down payment, balance, estimated cost, and profit are computed consistently.</p>
            </div>
        </div>
        <div class="col-md-4">
            <div class="feature-card h-100 p-4">
                <div class="feature-icon mb-3">03</div>
                <h2 class="h5">File-based SQL storage</h2>
                <p class="text-muted mb-0">SQLite stores records in one local SQL database file, so no hosting or database rental is needed for the demo.</p>
            </div>
        </div>
    </section>

    <div class="alert alert-info demo-note">
        <strong>Demo environment:</strong> registration uses a simulated email outbox stored locally.
        No real email is sent, no internet hosting is required, and the Java console capstone project remains separate.
    </div>
<?php else: ?>
    <div class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-center gap-3 mb-4">
        <div>
            <span class="hero-badge text-bg-warning">Dashboard</span>
            <h1 class="h2 fw-bold mt-2 mb-1">Welcome, <?= e($user['username']) ?></h1>
            <p class="text-muted mb-0">
                <?= $user['role'] === 'ADMIN' ? 'Owner/admin access: monitor orders, users, services, payments, and reports.' : 'Staff access: create and monitor customer printing orders.' ?>
            </p>
        </div>
        <div class="d-flex flex-column flex-sm-row gap-2">
            <a class="btn btn-warning btn-block-mobile" href="/order.php">Create Order</a>
            <a class="btn btn-outline-primary btn-block-mobile" href="/orders.php">View Orders</a>
        </div>
    </div>

    <section class="row g-3 mb-4">
        <div class="col-sm-6 col-xl-3">
            <div class="stat-card p-4">
                <div class="stat-label">Total orders</div>
                <div class="stat-value"><?= e($stats['total_orders']) ?></div>
            </div>
        </div>
        <div class="col-sm-6 col-xl-3">
            <div class="stat-card p-4">
                <div class="stat-label">Total sales</div>
                <div class="stat-value"><?= e(money($stats['total_sales'])) ?></div>
            </div>
        </div>
        <div class="col-sm-6 col-xl-3">
            <div class="stat-card p-4">
                <div class="stat-label">Collected</div>
                <div class="stat-value"><?= e(money($stats['payments_collected'])) ?></div>
            </div>
        </div>
        <div class="col-sm-6 col-xl-3">
            <div class="stat-card p-4">
                <div class="stat-label">Unpaid balance</div>
                <div class="stat-value"><?= e(money($stats['unpaid_balance'])) ?></div>
            </div>
        </div>
    </section>

    <section class="table-card card">
        <div class="card-body">
            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                <div>
                    <h2 class="h5 mb-1">Recent orders</h2>
                    <p class="text-muted small mb-0">Latest printing transactions saved in the local SQLite database.</p>
                </div>
                <a href="/orders.php" class="btn btn-sm btn-outline-primary">Open all orders</a>
            </div>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead>
                    <tr>
                        <th>Order</th>
                        <th>Customer</th>
                        <th>Item</th>
                        <th class="text-end">Total</th>
                        <th class="text-end">Balance</th>
                        <th>Status</th>
                    </tr>
                    </thead>
                    <tbody>
                    <?php if ($recentOrders === []): ?>
                        <tr><td colspan="6" class="text-center text-muted py-4">No orders yet. Create the first order using the order form.</td></tr>
                    <?php endif; ?>
                    <?php foreach ($recentOrders as $order): ?>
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
    </section>
<?php endif; ?>

<?php include __DIR__ . '/partials/footer.php'; ?>
