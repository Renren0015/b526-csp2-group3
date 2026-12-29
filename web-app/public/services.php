<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

$user = require_login();
$pageTitle = 'Services and Prices — Digital Printing System';
$errorsService = [];
$errorsOption = [];
$oldService = ['name' => '', 'base_price' => '', 'base_cost' => ''];
$oldOption = ['service_id' => '', 'option_type' => 'SIZE', 'name' => '', 'add_price' => '0', 'add_cost' => '0'];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (($user['role'] ?? '') !== 'ADMIN') {
        flash('danger', 'Only the owner/admin can change services and prices.');
        redirect('/services.php');
    }

    if (!valid_csrf($_POST['csrf_token'] ?? null)) {
        flash('danger', 'The form expired. Please try again.');
        redirect('/services.php');
    }

    $action = (string) ($_POST['action'] ?? '');

    if ($action === 'add_service') {
        $oldService = [
            'name' => post_value('name'),
            'base_price' => post_value('base_price'),
            'base_cost' => post_value('base_cost'),
        ];
        $validation = ServiceFormValidator::validateService($_POST);
        $errorsService = $validation['errors'];

        if ($errorsService === []) {
            try {
                $data = $validation['data'];
                $orderRepository->createService(
                    (string) $data['name'],
                    (float) $data['base_price'],
                    (float) $data['base_cost']
                );
                flash('success', 'Service added. Add SIZE, MATERIAL, and PRINT_TYPE options before using it in orders.');
                redirect('/services.php');
            } catch (PDOException) {
                $errorsService['name'] = 'That service name already exists.';
            }
        }
    } elseif ($action === 'add_option') {
        $oldOption = [
            'service_id' => post_value('service_id'),
            'option_type' => post_value('option_type'),
            'name' => post_value('name'),
            'add_price' => post_value('add_price'),
            'add_cost' => post_value('add_cost'),
        ];
        $validation = ServiceFormValidator::validateOption($_POST);
        $errorsOption = $validation['errors'];

        if ($errorsOption === []) {
            $data = $validation['data'];
            if ($orderRepository->findService((int) $data['service_id']) === null) {
                $errorsOption['service_id'] = 'Selected service was not found.';
            } else {
                try {
                    $orderRepository->createServiceOption(
                        (int) $data['service_id'],
                        (string) $data['option_type'],
                        (string) $data['name'],
                        (float) $data['add_price'],
                        (float) $data['add_cost']
                    );
                    flash('success', 'Service option added.');
                    redirect('/services.php');
                } catch (PDOException) {
                    $errorsOption['name'] = 'That option already exists for the selected service and type.';
                }
            }
        }
    } elseif ($action === 'delete_service') {
        $serviceId = filter_var($_POST['service_id'] ?? null, FILTER_VALIDATE_INT);
        if ($serviceId === false || $serviceId === null) {
            flash('warning', 'Invalid service.');
        } else {
            try {
                if ($orderRepository->deleteService($serviceId)) {
                    flash('success', 'Service deleted.');
                } else {
                    flash('warning', 'Service was not found.');
                }
            } catch (PDOException) {
                flash('danger', 'This service cannot be deleted because it is already used by an order.');
            }
        }
        redirect('/services.php');
    } elseif ($action === 'delete_option') {
        $optionId = filter_var($_POST['option_id'] ?? null, FILTER_VALIDATE_INT);
        if ($optionId === false || $optionId === null) {
            flash('warning', 'Invalid service option.');
        } else {
            try {
                if ($orderRepository->deleteServiceOption($optionId)) {
                    flash('success', 'Service option deleted.');
                } else {
                    flash('warning', 'Service option was not found.');
                }
            } catch (PDOException) {
                flash('danger', 'This option cannot be deleted because it is already used by an order.');
            }
        }
        redirect('/services.php');
    }
}

$services = $orderRepository->getServices();
$options = $orderRepository->getServiceOptions();
$optionsByService = [];
foreach ($options as $option) {
    $optionsByService[(int) $option['service_id']][] = $option;
}

include __DIR__ . '/partials/header.php';
?>

<div class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-center gap-3 mb-4">
    <div>
        <h1 class="h2 fw-bold mb-1">Services and Prices</h1>
        <p class="text-muted mb-0">Final order price is computed as base price plus the selected size, material, and print-type additions.</p>
    </div>
    <a href="/order.php" class="btn btn-warning btn-block-mobile">Create Order</a>
</div>

<div class="row g-4">
    <div class="<?= $user['role'] === 'ADMIN' ? 'col-lg-8' : 'col-12' ?>">
        <?php foreach ($services as $service): ?>
            <div class="table-card card mb-4">
                <div class="card-body p-4">
                    <div class="d-flex flex-column flex-md-row justify-content-between gap-3 mb-3">
                        <div>
                            <h2 class="h5 fw-bold mb-1">S<?= e($service['id']) ?> — <?= e($service['name']) ?></h2>
                            <div class="text-muted small">
                                Base price <?= e(money($service['base_price'])) ?> · Base cost <?= e(money($service['base_cost'])) ?>
                            </div>
                        </div>
                        <?php if ($user['role'] === 'ADMIN'): ?>
                            <div class="d-flex gap-2 align-self-start">
                                <a class="btn btn-sm btn-outline-primary" href="/service_edit.php?type=service&id=<?= e($service['id']) ?>">Edit Service</a>
                                <form method="post" action="/services.php">
                                    <?= csrf_field() ?>
                                    <input type="hidden" name="action" value="delete_service">
                                    <input type="hidden" name="service_id" value="<?= e($service['id']) ?>">
                                    <button class="btn btn-sm btn-outline-danger" type="submit" data-confirm="Delete this service and its unused options?">Delete</button>
                                </form>
                            </div>
                        <?php endif; ?>
                    </div>

                    <div class="table-responsive">
                        <table class="table align-middle mb-0">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>Type</th>
                                <th>Option</th>
                                <th class="text-end">Added price</th>
                                <th class="text-end">Added cost</th>
                                <?php if ($user['role'] === 'ADMIN'): ?><th></th><?php endif; ?>
                            </tr>
                            </thead>
                            <tbody>
                            <?php $serviceOptions = $optionsByService[(int) $service['id']] ?? []; ?>
                            <?php if ($serviceOptions === []): ?>
                                <tr><td colspan="6" class="text-center text-muted py-3">No options yet. Add SIZE, MATERIAL, and PRINT_TYPE options.</td></tr>
                            <?php endif; ?>
                            <?php foreach ($serviceOptions as $option): ?>
                                <tr>
                                    <td>O<?= e($option['id']) ?></td>
                                    <td><span class="badge text-bg-light border"><?= e($option['option_type']) ?></span></td>
                                    <td><?= e($option['name']) ?></td>
                                    <td class="text-end"><?= e(money($option['add_price'])) ?></td>
                                    <td class="text-end"><?= e(money($option['add_cost'])) ?></td>
                                    <?php if ($user['role'] === 'ADMIN'): ?>
                                        <td class="text-end">
                                            <div class="d-inline-flex gap-1">
                                                <a class="btn btn-sm btn-outline-primary" href="/service_edit.php?type=option&id=<?= e($option['id']) ?>">Edit</a>
                                                <form method="post" action="/services.php" class="d-inline">
                                                    <?= csrf_field() ?>
                                                    <input type="hidden" name="action" value="delete_option">
                                                    <input type="hidden" name="option_id" value="<?= e($option['id']) ?>">
                                                    <button class="btn btn-sm btn-outline-danger" type="submit" data-confirm="Delete this service option?">Delete</button>
                                                </form>
                                            </div>
                                        </td>
                                    <?php endif; ?>
                                </tr>
                            <?php endforeach; ?>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        <?php endforeach; ?>
    </div>

    <?php if ($user['role'] === 'ADMIN'): ?>
        <div class="col-lg-4">
            <div class="form-card card mb-4">
                <div class="card-body p-4">
                    <h2 class="h5 fw-bold mb-3">Add service</h2>
                    <form method="post" action="/services.php">
                        <?= csrf_field() ?>
                        <input type="hidden" name="action" value="add_service">
                        <div class="mb-3">
                            <label class="form-label required" for="service_name">Service name</label>
                            <input class="form-control <?= isset($errorsService['name']) ? 'is-invalid' : '' ?>" id="service_name" name="name" value="<?= e($oldService['name']) ?>" maxlength="100" required>
                            <div class="invalid-feedback server-error"><?= e($errorsService['name'] ?? '') ?></div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label required" for="base_price">Base price</label>
                            <input class="form-control <?= isset($errorsService['base_price']) ? 'is-invalid' : '' ?>" type="number" min="0.01" step="0.01" id="base_price" name="base_price" value="<?= e($oldService['base_price']) ?>" required>
                            <div class="invalid-feedback server-error"><?= e($errorsService['base_price'] ?? '') ?></div>
                        </div>
                        <div class="mb-4">
                            <label class="form-label required" for="base_cost">Base cost</label>
                            <input class="form-control <?= isset($errorsService['base_cost']) ? 'is-invalid' : '' ?>" type="number" min="0" step="0.01" id="base_cost" name="base_cost" value="<?= e($oldService['base_cost']) ?>" required>
                            <div class="invalid-feedback server-error"><?= e($errorsService['base_cost'] ?? '') ?></div>
                        </div>
                        <button class="btn btn-primary w-100" type="submit">Add Service</button>
                    </form>
                </div>
            </div>

            <div class="form-card card">
                <div class="card-body p-4">
                    <h2 class="h5 fw-bold mb-3">Add service option</h2>
                    <form method="post" action="/services.php">
                        <?= csrf_field() ?>
                        <input type="hidden" name="action" value="add_option">
                        <div class="mb-3">
                            <label class="form-label required" for="option_service_id">Service</label>
                            <select class="form-select <?= isset($errorsOption['service_id']) ? 'is-invalid' : '' ?>" id="option_service_id" name="service_id" required>
                                <option value="">Choose service...</option>
                                <?php foreach ($services as $service): ?>
                                    <option value="<?= e($service['id']) ?>" <?= (string) $oldOption['service_id'] === (string) $service['id'] ? 'selected' : '' ?>><?= e($service['name']) ?></option>
                                <?php endforeach; ?>
                            </select>
                            <div class="invalid-feedback server-error"><?= e($errorsOption['service_id'] ?? '') ?></div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label required" for="option_type">Option type</label>
                            <select class="form-select <?= isset($errorsOption['option_type']) ? 'is-invalid' : '' ?>" id="option_type" name="option_type" required>
                                <?php foreach (OrderRepository::OPTION_TYPES as $type): ?>
                                    <option value="<?= e($type) ?>" <?= $oldOption['option_type'] === $type ? 'selected' : '' ?>><?= e($type) ?></option>
                                <?php endforeach; ?>
                            </select>
                            <div class="invalid-feedback server-error"><?= e($errorsOption['option_type'] ?? '') ?></div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label required" for="option_name">Option name</label>
                            <input class="form-control <?= isset($errorsOption['name']) ? 'is-invalid' : '' ?>" id="option_name" name="name" value="<?= e($oldOption['name']) ?>" maxlength="50" required>
                            <div class="invalid-feedback server-error"><?= e($errorsOption['name'] ?? '') ?></div>
                        </div>
                        <div class="row g-2 mb-4">
                            <div class="col-6">
                                <label class="form-label required" for="add_price">+ Price</label>
                                <input class="form-control <?= isset($errorsOption['add_price']) ? 'is-invalid' : '' ?>" type="number" min="0" step="0.01" id="add_price" name="add_price" value="<?= e($oldOption['add_price']) ?>" required>
                                <div class="invalid-feedback server-error"><?= e($errorsOption['add_price'] ?? '') ?></div>
                            </div>
                            <div class="col-6">
                                <label class="form-label required" for="add_cost">+ Cost</label>
                                <input class="form-control <?= isset($errorsOption['add_cost']) ? 'is-invalid' : '' ?>" type="number" min="0" step="0.01" id="add_cost" name="add_cost" value="<?= e($oldOption['add_cost']) ?>" required>
                                <div class="invalid-feedback server-error"><?= e($errorsOption['add_cost'] ?? '') ?></div>
                            </div>
                        </div>
                        <button class="btn btn-warning w-100" type="submit">Add Option</button>
                    </form>
                </div>
            </div>
        </div>
    <?php endif; ?>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
