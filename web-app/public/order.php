<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

$pageTitle = 'Create Order — Digital Printing System';
$services = $orderRepository->getServices();
$allOptions = $orderRepository->getServiceOptions();
$errors = [];
$old = [
    'customer_name' => '',
    'contact_number' => '',
    'service_id' => '',
    'size_option_id' => '',
    'material_option_id' => '',
    'print_option_id' => '',
    'quantity' => '1',
    'down_payment' => '0',
];

$catalogData = [];
foreach ($services as $service) {
    $catalogData[(string) $service['id']] = [
        'name' => $service['name'],
        'base_price' => (float) $service['base_price'],
        'base_cost' => (float) $service['base_cost'],
        'options' => [
            'SIZE' => [],
            'MATERIAL' => [],
            'PRINT_TYPE' => [],
        ],
    ];
}
foreach ($allOptions as $option) {
    $serviceKey = (string) $option['service_id'];
    if (!isset($catalogData[$serviceKey])) {
        continue;
    }
    $catalogData[$serviceKey]['options'][$option['option_type']][] = [
        'id' => (int) $option['id'],
        'name' => $option['name'],
        'add_price' => (float) $option['add_price'],
        'add_cost' => (float) $option['add_cost'],
    ];
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $old = [
        'customer_name' => post_value('customer_name'),
        'contact_number' => post_value('contact_number'),
        'service_id' => post_value('service_id'),
        'size_option_id' => post_value('size_option_id'),
        'material_option_id' => post_value('material_option_id'),
        'print_option_id' => post_value('print_option_id'),
        'quantity' => post_value('quantity'),
        'down_payment' => post_value('down_payment'),
    ];

    if (!valid_csrf($_POST['csrf_token'] ?? null)) {
        $errors['general'] = 'The form expired. Please try again.';
    } else {
        $validServiceIds = array_map(static fn(array $service): int => (int) $service['id'], $services);
        $validation = OrderFormValidator::validate($_POST, $validServiceIds);
        $errors = $validation['errors'];
        $data = $validation['data'];

        if ($errors === []) {
            try {
                $currentUser = current_user();
                $encodingUserId = $currentUser !== null
                    ? (int) $currentUser['id']
                    : $orderRepository->getDefaultStaffUserId();

                $result = $orderRepository->createOrder(
                    (string) $data['customer_name'],
                    (string) $data['contact_number'],
                    (int) $data['service_id'],
                    (int) $data['size_option_id'],
                    (int) $data['material_option_id'],
                    (int) $data['print_option_id'],
                    (int) $data['quantity'],
                    (float) $data['down_payment'],
                    $encodingUserId
                );

                flash(
                    'success',
                    'Order <strong>#' . e($result['order_id']) . '</strong> was saved. Total: <strong>'
                    . e(money($result['total_amount'])) . '</strong>. Balance: <strong>'
                    . e(money($result['balance'])) . '</strong>. Status: <strong>PENDING</strong>.'
                );
                redirect('/order.php');
            } catch (InvalidArgumentException $exception) {
                $errors['general'] = $exception->getMessage();
            } catch (Throwable) {
                $errors['general'] = 'The order could not be saved. Please check the selected service and try again.';
            }
        }
    }
}

$catalogJson = json_encode($catalogData, JSON_HEX_TAG | JSON_HEX_AMP | JSON_HEX_APOS | JSON_HEX_QUOT);
include __DIR__ . '/partials/header.php';
?>

<div class="row g-4">
    <div class="col-lg-7">
        <div class="form-card card">
            <div class="card-body p-4 p-lg-5">
                <span class="hero-badge text-bg-warning mb-2">Responsive validated form</span>
                <h1 class="h3 fw-bold mt-2">Create Printing Order</h1>
                <p class="text-muted mb-4">
                    Customers do not need an account. If a guest submits this demo form, the order is encoded under the sample staff account.
                </p>

                <?php if (isset($errors['general'])): ?>
                    <div class="alert alert-danger"><?= e($errors['general']) ?></div>
                <?php endif; ?>

                <form method="post" action="/order.php" data-order-form novalidate>
                    <?= csrf_field() ?>
                    <div class="mb-3">
                        <label class="form-label required" for="customer_name">Customer name</label>
                        <input class="form-control <?= isset($errors['customer_name']) ? 'is-invalid' : '' ?>" type="text" id="customer_name" name="customer_name" value="<?= e($old['customer_name']) ?>" maxlength="100" required>
                        <div class="invalid-feedback server-error" data-error-for="customer_name"><?= e($errors['customer_name'] ?? '') ?></div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label required" for="contact_number">Contact number</label>
                        <input class="form-control <?= isset($errors['contact_number']) ? 'is-invalid' : '' ?>" type="tel" id="contact_number" name="contact_number" value="<?= e($old['contact_number']) ?>" maxlength="20" required>
                        <div class="invalid-feedback server-error" data-error-for="contact_number"><?= e($errors['contact_number'] ?? '') ?></div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label required" for="service_id">Printing service</label>
                        <select class="form-select <?= isset($errors['service_id']) ? 'is-invalid' : '' ?>" id="service_id" name="service_id" required>
                            <option value="">Choose a service...</option>
                            <?php foreach ($services as $service): ?>
                                <option value="<?= e($service['id']) ?>" <?= (string) $old['service_id'] === (string) $service['id'] ? 'selected' : '' ?>>
                                    <?= e($service['name']) ?> — base <?= e(money($service['base_price'])) ?>
                                </option>
                            <?php endforeach; ?>
                        </select>
                        <div class="invalid-feedback server-error" data-error-for="service_id"><?= e($errors['service_id'] ?? '') ?></div>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-4">
                            <label class="form-label required" for="size_option_id">Size</label>
                            <select class="form-select <?= isset($errors['size_option_id']) ? 'is-invalid' : '' ?>" id="size_option_id" name="size_option_id" data-option-select="SIZE" data-selected="<?= e($old['size_option_id']) ?>" required>
                                <option value="">Choose service first</option>
                            </select>
                            <div class="invalid-feedback server-error" data-error-for="size_option_id"><?= e($errors['size_option_id'] ?? '') ?></div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label required" for="material_option_id">Material</label>
                            <select class="form-select <?= isset($errors['material_option_id']) ? 'is-invalid' : '' ?>" id="material_option_id" name="material_option_id" data-option-select="MATERIAL" data-selected="<?= e($old['material_option_id']) ?>" required>
                                <option value="">Choose service first</option>
                            </select>
                            <div class="invalid-feedback server-error" data-error-for="material_option_id"><?= e($errors['material_option_id'] ?? '') ?></div>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label required" for="print_option_id">Print type</label>
                            <select class="form-select <?= isset($errors['print_option_id']) ? 'is-invalid' : '' ?>" id="print_option_id" name="print_option_id" data-option-select="PRINT_TYPE" data-selected="<?= e($old['print_option_id']) ?>" required>
                                <option value="">Choose service first</option>
                            </select>
                            <div class="invalid-feedback server-error" data-error-for="print_option_id"><?= e($errors['print_option_id'] ?? '') ?></div>
                        </div>
                    </div>

                    <div class="row g-3 mb-4">
                        <div class="col-sm-6">
                            <label class="form-label required" for="quantity">Quantity</label>
                            <input class="form-control <?= isset($errors['quantity']) ? 'is-invalid' : '' ?>" type="number" id="quantity" name="quantity" value="<?= e($old['quantity']) ?>" min="1" max="100000" step="1" required>
                            <div class="invalid-feedback server-error" data-error-for="quantity"><?= e($errors['quantity'] ?? '') ?></div>
                        </div>
                        <div class="col-sm-6">
                            <label class="form-label required" for="down_payment">Down payment</label>
                            <input class="form-control <?= isset($errors['down_payment']) ? 'is-invalid' : '' ?>" type="number" id="down_payment" name="down_payment" value="<?= e($old['down_payment']) ?>" min="0" step="0.01" required>
                            <div class="invalid-feedback server-error" data-error-for="down_payment"><?= e($errors['down_payment'] ?? '') ?></div>
                        </div>
                    </div>

                    <div class="calculation-panel p-3 mb-4">
                        <div class="calculation-row"><span>Computed unit price</span><strong data-unit-price>PHP 0.00</strong></div>
                        <div class="calculation-row"><span>Total amount</span><strong data-total-amount>PHP 0.00</strong></div>
                        <div class="calculation-row"><span>Estimated balance</span><strong data-balance>PHP 0.00</strong></div>
                    </div>

                    <button class="btn btn-warning btn-lg w-100" type="submit">Save Order</button>
                </form>
            </div>
        </div>
    </div>

    <div class="col-lg-5">
        <div class="table-card card mb-4">
            <div class="card-body p-4">
                <h2 class="h5 fw-bold">Service catalog</h2>
                <p class="text-muted small">Final price = base price + size/material/print-type additions. The server recomputes everything before saving.</p>
                <?php foreach ($services as $service): ?>
                    <div class="border rounded-3 p-3 mb-3">
                        <div class="d-flex justify-content-between align-items-start gap-2">
                            <div>
                                <h3 class="h6 fw-bold mb-1"><?= e($service['name']) ?></h3>
                                <div class="small text-muted">Base <?= e(money($service['base_price'])) ?> / cost <?= e(money($service['base_cost'])) ?></div>
                            </div>
                        </div>
                        <div class="small mt-2">
                            <?php foreach ($allOptions as $option): ?>
                                <?php if ((int) $option['service_id'] === (int) $service['id']): ?>
                                    <span class="badge text-bg-light border me-1 mb-1">
                                        <?= e($option['option_type']) ?>: <?= e($option['name']) ?>
                                        <?= (float) $option['add_price'] > 0 ? '+' . e(money($option['add_price'])) : '' ?>
                                    </span>
                                <?php endif; ?>
                            <?php endforeach; ?>
                        </div>
                    </div>
                <?php endforeach; ?>
            </div>
        </div>

        <div class="alert alert-info demo-note">
            Validation runs in the browser for quick feedback and again in PHP before saving.
            Option IDs are also checked server-side so one service cannot use another service's options.
        </div>
    </div>
</div>

<script type="application/json" id="catalog-data"><?= $catalogJson ?></script>
<?php include __DIR__ . '/partials/footer.php'; ?>
