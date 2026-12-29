<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

require_admin();
$pageTitle = 'User Accounts — Digital Printing System';
$errors = [];
$old = ['username' => '', 'email' => '', 'role' => 'STAFF'];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!valid_csrf($_POST['csrf_token'] ?? null)) {
        $errors['general'] = 'The form expired. Please try again.';
    } else {
        $username = post_value('username');
        $email = post_value('email');
        $role = post_value('role');
        $password = (string) ($_POST['password'] ?? '');
        $confirmPassword = (string) ($_POST['confirm_password'] ?? '');
        $old = ['username' => $username, 'email' => $email, 'role' => $role];

        if (!in_array($role, ['ADMIN', 'STAFF'], true)) {
            $errors['role'] = 'Choose a valid account role.';
        }

        $validation = $authService->validateRegistration($username, $email, $password, $confirmPassword);
        $errors = array_merge($errors, $validation['errors']);

        if ($errors === []) {
            $userRepository->createUser(
                $validation['data']['username'],
                $validation['data']['email'],
                password_hash($password, PASSWORD_DEFAULT),
                $role
            );
            flash('success', 'User account created as ' . e($role) . '.');
            redirect('/users.php');
        }
    }
}

$users = $userRepository->getUsers();
$pendingCount = $userRepository->countPendingRegistrations();
include __DIR__ . '/partials/header.php';
?>

<div class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-center gap-3 mb-4">
    <div>
        <h1 class="h2 fw-bold mb-1">User Accounts</h1>
        <p class="text-muted mb-0">Admin-only account management. Public registration creates STAFF accounts only.</p>
    </div>
    <span class="badge text-bg-warning align-self-start align-self-lg-center"><?= e($pendingCount) ?> pending verification</span>
</div>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="table-card card">
            <div class="card-body p-4">
                <h2 class="h5 fw-bold mb-3">Verified users</h2>
                <div class="table-responsive">
                    <table class="table align-middle">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Username</th>
                            <th>Email</th>
                            <th>Role</th>
                            <th>Verified</th>
                        </tr>
                        </thead>
                        <tbody>
                        <?php foreach ($users as $account): ?>
                            <tr>
                                <td><?= e($account['id']) ?></td>
                                <td><?= e($account['username']) ?></td>
                                <td><?= e($account['email']) ?></td>
                                <td><span class="badge <?= $account['role'] === 'ADMIN' ? 'text-bg-dark' : 'text-bg-primary' ?>"><?= e($account['role']) ?></span></td>
                                <td class="small text-muted"><?= e($account['email_verified_at']) ?></td>
                            </tr>
                        <?php endforeach; ?>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <div class="col-lg-4">
        <div class="form-card card">
            <div class="card-body p-4">
                <h2 class="h5 fw-bold mb-3">Create account</h2>
                <?php if (isset($errors['general'])): ?>
                    <div class="alert alert-danger"><?= e($errors['general']) ?></div>
                <?php endif; ?>
                <form method="post" action="/users.php">
                    <?= csrf_field() ?>
                    <div class="mb-3">
                        <label class="form-label required" for="username">Username</label>
                        <input class="form-control <?= isset($errors['username']) ? 'is-invalid' : '' ?>" id="username" name="username" value="<?= e($old['username']) ?>" required>
                        <div class="invalid-feedback server-error"><?= e($errors['username'] ?? '') ?></div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label required" for="email">Email</label>
                        <input class="form-control <?= isset($errors['email']) ? 'is-invalid' : '' ?>" type="email" id="email" name="email" value="<?= e($old['email']) ?>" required>
                        <div class="invalid-feedback server-error"><?= e($errors['email'] ?? '') ?></div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label required" for="role">Role</label>
                        <select class="form-select <?= isset($errors['role']) ? 'is-invalid' : '' ?>" id="role" name="role">
                            <option value="STAFF" <?= $old['role'] === 'STAFF' ? 'selected' : '' ?>>STAFF</option>
                            <option value="ADMIN" <?= $old['role'] === 'ADMIN' ? 'selected' : '' ?>>ADMIN</option>
                        </select>
                        <div class="invalid-feedback server-error"><?= e($errors['role'] ?? '') ?></div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label required" for="password">Password</label>
                        <input class="form-control <?= isset($errors['password']) ? 'is-invalid' : '' ?>" type="password" id="password" name="password" required>
                        <div class="invalid-feedback server-error"><?= e($errors['password'] ?? '') ?></div>
                    </div>
                    <div class="mb-4">
                        <label class="form-label required" for="confirm_password">Confirm password</label>
                        <input class="form-control <?= isset($errors['confirm_password']) ? 'is-invalid' : '' ?>" type="password" id="confirm_password" name="confirm_password" required>
                        <div class="invalid-feedback server-error"><?= e($errors['confirm_password'] ?? '') ?></div>
                    </div>
                    <button class="btn btn-primary w-100" type="submit">Create User</button>
                </form>
            </div>
        </div>
    </div>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
