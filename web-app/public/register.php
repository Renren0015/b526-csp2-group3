<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

if (current_user() !== null) {
    redirect('/index.php');
}

$pageTitle = 'Register — Digital Printing System';
$errors = [];
$old = ['username' => '', 'email' => ''];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $username = post_value('username');
    $email = post_value('email');
    $password = (string) ($_POST['password'] ?? '');
    $confirmPassword = (string) ($_POST['confirm_password'] ?? '');
    $old = ['username' => $username, 'email' => $email];

    if (!valid_csrf($_POST['csrf_token'] ?? null)) {
        $errors['general'] = 'The form expired. Please try again.';
    } else {
        $validation = $authService->validateRegistration($username, $email, $password, $confirmPassword);
        $errors = $validation['errors'];

        if ($errors === []) {
            $pending = $authService->startRegistration($validation['data']['username'], $validation['data']['email'], $password);
            flash('success', 'Registration created. Enter the verification code to activate the account.');
            flash('warning', 'Demo email simulation: verification code <strong>' . e($pending['demo_code']) . '</strong>. It is also written to <code>database/mail_outbox.log</code>.');
            redirect('/verify.php?email=' . urlencode($validation['data']['email']));
        }
    }
}

include __DIR__ . '/partials/header.php';
?>

<div class="row justify-content-center">
    <div class="col-md-9 col-lg-7 col-xl-6">
        <div class="form-card card">
            <div class="card-body p-4 p-lg-5">
                <h1 class="h3 fw-bold mb-2">Register Staff Account</h1>
                <p class="text-muted mb-4">
                    The account is saved only after the simulated email verification code is entered correctly.
                </p>

                <?php if (isset($errors['general'])): ?>
                    <div class="alert alert-danger"><?= e($errors['general']) ?></div>
                <?php endif; ?>

                <form method="post" action="/register.php">
                    <?= csrf_field() ?>
                    <div class="mb-3">
                        <label class="form-label required" for="username">Username</label>
                        <input class="form-control <?= isset($errors['username']) ? 'is-invalid' : '' ?>" type="text" id="username" name="username" value="<?= e($old['username']) ?>" minlength="3" maxlength="30" pattern="[A-Za-z0-9_]+" required>
                        <div class="invalid-feedback server-error"><?= e($errors['username'] ?? '') ?></div>
                        <div class="form-text">3 to 30 characters: letters, numbers, or underscore.</div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label required" for="email">Email address</label>
                        <input class="form-control <?= isset($errors['email']) ? 'is-invalid' : '' ?>" type="email" id="email" name="email" value="<?= e($old['email']) ?>" maxlength="120" required>
                        <div class="invalid-feedback server-error"><?= e($errors['email'] ?? '') ?></div>
                    </div>

                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <label class="form-label required" for="password">Password</label>
                            <input class="form-control <?= isset($errors['password']) ? 'is-invalid' : '' ?>" type="password" id="password" name="password" minlength="8" required>
                            <div class="invalid-feedback server-error"><?= e($errors['password'] ?? '') ?></div>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label required" for="confirm_password">Confirm password</label>
                            <input class="form-control <?= isset($errors['confirm_password']) ? 'is-invalid' : '' ?>" type="password" id="confirm_password" name="confirm_password" minlength="8" required>
                            <div class="invalid-feedback server-error"><?= e($errors['confirm_password'] ?? '') ?></div>
                        </div>
                    </div>

                    <button class="btn btn-primary w-100" type="submit">Send verification code</button>
                </form>

                <div class="alert alert-info small demo-note mt-4 mb-0">
                    This local prototype simulates email using <code>database/mail_outbox.log</code>. No real email is sent.
                    New verified accounts are created as <strong>STAFF</strong> for safety.
                </div>
            </div>
        </div>
    </div>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
