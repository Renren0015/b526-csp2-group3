<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

if (current_user() !== null) {
    redirect('/index.php');
}

$pageTitle = 'Verify Email — Digital Printing System';
$error = null;
$email = trim((string) ($_GET['email'] ?? ''));

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $email = post_value('email');
    $code = post_value('verification_code');

    if (!valid_csrf($_POST['csrf_token'] ?? null)) {
        $error = 'The form expired. Please try again.';
    } elseif ($email === '' || $code === '') {
        $error = 'Enter the email address and verification code.';
    } else {
        $result = $authService->verifyRegistration($email, $code);
        if (($result['success'] ?? false) === true) {
            flash('success', 'Email verified successfully. You may now log in as ' . e($result['user']['username']) . '.');
            redirect('/login.php');
        }
        $error = $result['error'] ?? 'Verification failed.';
    }
}

include __DIR__ . '/partials/header.php';
?>

<div class="row justify-content-center">
    <div class="col-md-8 col-lg-6 col-xl-5">
        <div class="form-card card">
            <div class="card-body p-4 p-lg-5">
                <h1 class="h3 fw-bold mb-2">Verify Email</h1>
                <p class="text-muted mb-4">Enter the 6-digit code from the simulated email outbox. Codes expire after 10 minutes.</p>

                <?php if ($error !== null): ?>
                    <div class="alert alert-danger"><?= e($error) ?></div>
                <?php endif; ?>

                <form method="post" action="/verify.php">
                    <?= csrf_field() ?>
                    <div class="mb-3">
                        <label class="form-label required" for="email">Email address</label>
                        <input class="form-control" type="email" id="email" name="email" value="<?= e($email) ?>" required>
                    </div>
                    <div class="mb-4">
                        <label class="form-label required" for="verification_code">Verification code</label>
                        <input class="form-control text-center fs-4 letter-spacing" type="text" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" id="verification_code" name="verification_code" required>
                        <div class="form-text">Six digits only.</div>
                    </div>
                    <button class="btn btn-primary w-100" type="submit">Verify and create account</button>
                </form>

                <div class="alert alert-warning small demo-note mt-4 mb-0">
                    Demo outbox location: <code>database/mail_outbox.log</code>.
                    In a production system, the code would be sent through SMTP instead of being exposed locally.
                </div>
            </div>
        </div>
    </div>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
