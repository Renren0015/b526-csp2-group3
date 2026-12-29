<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

$user = require_login();
$orderId = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);

if ($orderId === false || $orderId === null) {
    flash('warning', 'Invalid order number.');
    redirect('/orders.php');
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!valid_csrf($_POST['csrf_token'] ?? null)) {
        flash('danger', 'The form expired. Please try again.');
        redirect('/order_view.php?id=' . $orderId);
    }

    try {
        $action = (string) ($_POST['action'] ?? '');
        if ($action === 'update_status') {
            $orderRepository->updateOrderStatus($orderId, (string) ($_POST['status'] ?? ''));
            flash('success', 'Order status updated.');
        } elseif ($action === 'add_payment') {
            $amountRaw = trim((string) ($_POST['amount'] ?? ''));
            if (!is_numeric($amountRaw)) {
                throw new InvalidArgumentException('Enter a valid payment amount.');
            }
            $result = $orderRepository->addPayment($orderId, round((float) $amountRaw, 2), (int) $user['id']);
            flash('success', 'Payment recorded. New balance: ' . e(money($result['new_balance'])) . '.');
        } else {
            flash('warning', 'Unknown order action.');
        }
    } catch (InvalidArgumentException $exception) {
        flash('danger', e($exception->getMessage()));
    }

    redirect('/order_view.php?id=' . $orderId);
}

$order = $orderRepository->findOrder($orderId);
if ($order === null) {
    flash('warning', 'Order was not found.');
    redirect('/orders.php');
}
$payments = $orderRepository->getPaymentsForOrder($orderId);
$pageTitle = 'Order #' . $orderId . ' — Digital Printing System';

include __DIR__ . '/partials/header.php';
?>

<div class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-center gap-3 mb-4">
    <div>
        <a href="/orders.php" class="small text-decoration-none">&larr; Back to orders</a>
        <h1 class="h2 fw-bold mb-1 mt-2">Order #<?= e($order['id']) ?></h1>
        <p class="text-muted mb-0">Created <?= e($order['created_at']) ?></p>
    </div>
    <span class="badge status-badge status-<?= e($order['status']) ?> fs-6 px-3 py-2"><?= e($order['status']) ?></span>
</div>

<div class="row g-4">
    <div class="col-lg-7">
        <div class="table-card card mb-4">
            <div class="card-body p-4">
                <h2 class="h5 fw-bold mb-3">Order details</h2>
                <div class="row g-3">
                    <div class="col-sm-6">
                        <div class="text-muted small">Customer</div>
                        <div class="fw-semibold"><?= e($order['customer_name']) ?></div>
                        <div class="small text-muted"><?= e($order['contact_number']) ?></div>
                    </div>
                    <div class="col-sm-6">
                        <div class="text-muted small">Service</div>
                        <div class="fw-semibold"><?= e($order['service_name']) ?></div>
                        <div class="small text-muted"><?= e($order['print_name']) ?> / <?= e($order['size_name']) ?> / <?= e($order['material_name']) ?></div>
                    </div>
                    <div class="col-sm-4">
                        <div class="text-muted small">Quantity</div>
                        <div class="fw-semibold"><?= e($order['quantity']) ?></div>
                    </div>
                    <div class="col-sm-4">
                        <div class="text-muted small">Unit price</div>
                        <div class="fw-semibold"><?= e(money($order['unit_price'])) ?></div>
                    </div>
                    <div class="col-sm-4">
                        <div class="text-muted small">Estimated unit cost</div>
                        <div class="fw-semibold"><?= e(money($order['unit_cost'])) ?></div>
                    </div>
                </div>
                <hr>
                <div class="calculation-row fs-5"><span>Total amount</span><strong><?= e(money($order['total_amount'])) ?></strong></div>
                <div class="calculation-row fs-5"><span>Remaining balance</span><strong><?= e(money($order['balance'])) ?></strong></div>
                <div class="calculation-row"><span>Estimated profit</span><strong><?= e(money(((float) $order['unit_price'] - (float) $order['unit_cost']) * (int) $order['quantity'])) ?></strong></div>
            </div>
        </div>

        <div class="table-card card">
            <div class="card-body p-4">
                <h2 class="h5 fw-bold mb-3">Payment history</h2>
                <div class="table-responsive">
                    <table class="table align-middle">
                        <thead><tr><th>ID</th><th>Encoded by</th><th class="text-end">Amount</th><th>Date</th></tr></thead>
                        <tbody>
                        <?php if ($payments === []): ?>
                            <tr><td colspan="4" class="text-center text-muted py-4">No payments recorded yet.</td></tr>
                        <?php endif; ?>
                        <?php foreach ($payments as $payment): ?>
                            <tr>
                                <td>#<?= e($payment['id']) ?></td>
                                <td><?= e($payment['staff_username']) ?></td>
                                <td class="text-end"><?= e(money($payment['amount'])) ?></td>
                                <td class="small text-muted"><?= e($payment['paid_at']) ?></td>
                            </tr>
                        <?php endforeach; ?>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <div class="col-lg-5">
        <div class="form-card card mb-4">
            <div class="card-body p-4">
                <h2 class="h5 fw-bold mb-3">Update status</h2>
                <form method="post" action="/order_view.php?id=<?= e($order['id']) ?>">
                    <?= csrf_field() ?>
                    <input type="hidden" name="action" value="update_status">
                    <label class="form-label required" for="status">New status</label>
                    <select class="form-select mb-3" id="status" name="status">
                        <?php foreach (OrderRepository::STATUSES as $status): ?>
                            <option value="<?= e($status) ?>" <?= $order['status'] === $status ? 'selected' : '' ?>><?= e($status) ?></option>
                        <?php endforeach; ?>
                    </select>
                    <button class="btn btn-primary w-100" type="submit">Update Status</button>
                    <div class="form-text mt-2">CLAIMED is rejected while the order still has a balance.</div>
                </form>
            </div>
        </div>

        <div class="form-card card">
            <div class="card-body p-4">
                <h2 class="h5 fw-bold mb-3">Record payment</h2>
                <?php if ((float) $order['balance'] <= 0.009): ?>
                    <div class="alert alert-success mb-0">This order is fully paid.</div>
                <?php else: ?>
                    <form method="post" action="/order_view.php?id=<?= e($order['id']) ?>">
                        <?= csrf_field() ?>
                        <input type="hidden" name="action" value="add_payment">
                        <label class="form-label required" for="amount">Payment amount</label>
                        <input class="form-control mb-3" type="number" id="amount" name="amount" min="0.01" max="<?= e($order['balance']) ?>" step="0.01" required>
                        <button class="btn btn-warning w-100" type="submit">Save Payment</button>
                        <div class="form-text mt-2">Maximum accepted amount: <?= e(money($order['balance'])) ?>.</div>
                    </form>
                <?php endif; ?>
            </div>
        </div>
    </div>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
