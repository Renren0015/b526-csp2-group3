<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

require_admin();
$type = (string) ($_GET['type'] ?? '');
$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);

if (!in_array($type, ['service', 'option'], true) || $id === false || $id === null) {
    flash('warning', 'Invalid service edit request.');
    redirect('/services.php');
}

$errors = [];

if ($type === 'service') {
    $service = $orderRepository->findService($id);
    if ($service === null) {
        flash('warning', 'Service was not found.');
        redirect('/services.php');
    }

    $old = [
        'name' => $service['name'],
        'base_price' => $service['base_price'],
        'base_cost' => $service['base_cost'],
    ];

    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        if (!valid_csrf($_POST['csrf_token'] ?? null)) {
            $errors['general'] = 'The form expired. Please try again.';
        } else {
            $old = [
                'name' => post_value('name'),
                'base_price' => post_value('base_price'),
                'base_cost' => post_value('base_cost'),
            ];
            $validation = ServiceFormValidator::validateService($_POST);
            $errors = $validation['errors'];

            if ($errors === []) {
                try {
                    $data = $validation['data'];
                    $orderRepository->updateService(
                        $id,
                        (string) $data['name'],
                        (float) $data['base_price'],
                        (float) $data['base_cost']
                    );
                    flash('success', 'Service updated. Existing orders keep their original saved prices.');
                    redirect('/services.php');
                } catch (PDOException) {
                    $errors['name'] = 'That service name already exists.';
                }
            }
        }
    }

    $pageTitle = 'Edit Service — Digital Printing System';
    include __DIR__ . '/partials/header.php';
    ?>

    <div class="row justify-content-center">
        <div class="col-lg-7 col-xl-6">
            <div class="form-card card">
                <div class="card-body p-4 p-lg-5">
                    <a href="/services.php" class="small text-decoration-none">&larr; Back to services</a>
                    <h1 class="h3 fw-bold mt-2 mb-4">Edit Service S<?= e($id) ?></h1>
                    <?php if (isset($errors['general'])): ?>
                        <div class="alert alert-danger"><?= e($errors['general']) ?></div>
                    <?php endif; ?>
                    <form method="post" action="/service_edit.php?type=service&id=<?= e($id) ?>">
                        <?= csrf_field() ?>
                        <div class="mb-3">
                            <label class="form-label required" for="name">Service name</label>
                            <input class="form-control <?= isset($errors['name']) ? 'is-invalid' : '' ?>" id="name" name="name" value="<?= e($old['name']) ?>" maxlength="100" required>
                            <div class="invalid-feedback server-error"><?= e($errors['name'] ?? '') ?></div>
                        </div>
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label class="form-label required" for="base_price">Base price</label>
                                <input class="form-control <?= isset($errors['base_price']) ? 'is-invalid' : '' ?>" type="number" min="0.01" step="0.01" id="base_price" name="base_price" value="<?= e($old['base_price']) ?>" required>
                                <div class="invalid-feedback server-error"><?= e($errors['base_price'] ?? '') ?></div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label required" for="base_cost">Base cost</label>
                                <input class="form-control <?= isset($errors['base_cost']) ? 'is-invalid' : '' ?>" type="number" min="0" step="0.01" id="base_cost" name="base_cost" value="<?= e($old['base_cost']) ?>" required>
                                <div class="invalid-feedback server-error"><?= e($errors['base_cost'] ?? '') ?></div>
                            </div>
                        </div>
                        <button class="btn btn-primary w-100" type="submit">Save Service Changes</button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <?php include __DIR__ . '/partials/footer.php';
    exit;
}

$option = $orderRepository->findOption($id);
if ($option === null) {
    flash('warning', 'Service option was not found.');
    redirect('/services.php');
}
$service = $orderRepository->findService((int) $option['service_id']);

$old = [
    'option_type' => $option['option_type'],
    'name' => $option['name'],
    'add_price' => $option['add_price'],
    'add_cost' => $option['add_cost'],
];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!valid_csrf($_POST['csrf_token'] ?? null)) {
        $errors['general'] = 'The form expired. Please try again.';
    } else {
        $old = [
            'option_type' => post_value('option_type'),
            'name' => post_value('name'),
            'add_price' => post_value('add_price'),
            'add_cost' => post_value('add_cost'),
        ];
        $_POST['service_id'] = (string) $option['service_id'];
        $validation = ServiceFormValidator::validateOption($_POST);
        $errors = $validation['errors'];
        unset($errors['service_id']);

        if ($errors === []) {
            try {
                $data = $validation['data'];
                $orderRepository->updateServiceOption(
                    $id,
                    (string) $data['option_type'],
                    (string) $data['name'],
                    (float) $data['add_price'],
                    (float) $data['add_cost']
                );
                flash('success', 'Service option updated. Existing orders keep their original saved prices.');
                redirect('/services.php');
            } catch (PDOException) {
                $errors['name'] = 'That option already exists for this service and type.';
            }
        }
    }
}

$pageTitle = 'Edit Service Option — Digital Printing System';
include __DIR__ . '/partials/header.php';
?>

<div class="row justify-content-center">
    <div class="col-lg-7 col-xl-6">
        <div class="form-card card">
            <div class="card-body p-4 p-lg-5">
                <a href="/services.php" class="small text-decoration-none">&larr; Back to services</a>
                <h1 class="h3 fw-bold mt-2 mb-1">Edit Option O<?= e($id) ?></h1>
                <p class="text-muted mb-4">Service: <?= e($service['name'] ?? 'Unknown') ?></p>
                <?php if (isset($errors['general'])): ?>
                    <div class="alert alert-danger"><?= e($errors['general']) ?></div>
                <?php endif; ?>
                <form method="post" action="/service_edit.php?type=option&id=<?= e($id) ?>">
                    <?= csrf_field() ?>
                    <div class="mb-3">
                        <label class="form-label required" for="option_type">Option type</label>
                        <select class="form-select <?= isset($errors['option_type']) ? 'is-invalid' : '' ?>" id="option_type" name="option_type" required>
                            <?php foreach (OrderRepository::OPTION_TYPES as $optionType): ?>
                                <option value="<?= e($optionType) ?>" <?= $old['option_type'] === $optionType ? 'selected' : '' ?>><?= e($optionType) ?></option>
                            <?php endforeach; ?>
                        </select>
                        <div class="invalid-feedback server-error"><?= e($errors['option_type'] ?? '') ?></div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label required" for="name">Option name</label>
                        <input class="form-control <?= isset($errors['name']) ? 'is-invalid' : '' ?>" id="name" name="name" value="<?= e($old['name']) ?>" maxlength="50" required>
                        <div class="invalid-feedback server-error"><?= e($errors['name'] ?? '') ?></div>
                    </div>
                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <label class="form-label required" for="add_price">Additional price</label>
                            <input class="form-control <?= isset($errors['add_price']) ? 'is-invalid' : '' ?>" type="number" min="0" step="0.01" id="add_price" name="add_price" value="<?= e($old['add_price']) ?>" required>
                            <div class="invalid-feedback server-error"><?= e($errors['add_price'] ?? '') ?></div>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label required" for="add_cost">Additional cost</label>
                            <input class="form-control <?= isset($errors['add_cost']) ? 'is-invalid' : '' ?>" type="number" min="0" step="0.01" id="add_cost" name="add_cost" value="<?= e($old['add_cost']) ?>" required>
                            <div class="invalid-feedback server-error"><?= e($errors['add_cost'] ?? '') ?></div>
                        </div>
                    </div>
                    <button class="btn btn-primary w-100" type="submit">Save Option Changes</button>
                </form>
            </div>
        </div>
    </div>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
