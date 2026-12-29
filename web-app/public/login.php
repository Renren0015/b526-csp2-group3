<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

if (current_user() !== null) {
    redirect('/index.php');
}

$pageTitle = 'Login — Digital Printing System';
$errors = [];
$login = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $login = post_value('login');
    $password = (string) ($_POST['password'] ?? '');

    if (!valid_csrf($_POST['csrf_token'] ?? null)) {
        $errors['general'] = 'The form expired. Please try again.';
    } elseif ($login === '' || $password === '') {
        $errors['general'] = 'Enter your username/email and password.';
    } else {
        $user = $authService->attemptLogin($login, $password);
        if ($user === null) {
            $errors['general'] = 'Invalid login credentials.';
        } else {
            session_regenerate_id(true);
            $_SESSION['user'] = $user;
            flash('success', 'Login successful. Welcome, ' . e($user['username']) . '!');
            redirect('/index.php');
        }
    }
}

include __DIR__ . '/partials/header.php';
?>

<div class="row justify-content-center">
    <div class="col-md-8 col-lg-6 col-xl-5">
        <div class="form-card card">
            <div class="card-body p-4 p-lg-5">
                <h1 class="h3 fw-bold mb-2">Staff Login</h1>
                <p class="text-muted mb-4">Use your username or email to open the printing system dashboard.</p>

                <?php if (isset($errors['general'])): ?>
                    <div class="alert alert-danger"><?= e($errors['general']) ?></div>
                <?php endif; ?>

                <form method="post" action="/login.php">
                    <?= csrf_field() ?>
                    <div class="mb-3">
                        <label class="form-label required" for="login">Username or email</label>
                        <input class="form-control" type="text" id="login" name="login" value="<?= e($login) ?>" required autofocus>
                    </div>
                    <div class="mb-4">
                        <label class="form-label required" for="password">Password</label>
                        <input class="form-control" type="password" id="password" name="password" required>
                    </div>
                    <button class="btn btn-primary w-100" type="submit">Login</button>
                </form>

                <hr class="my-4">
                <p class="small text-muted mb-2">No verified account yet?</p>
                <a href="/register.php" class="btn btn-outline-primary w-100">Register with email verification</a>

                <details class="mt-4 small text-muted">
                    <summary>Local demo accounts</summary>
                    <div class="mt-2">
                        <div><strong>Admin:</strong> owner / admin123</div>
                        <div><strong>Staff:</strong> staff01 / staff123</div>
                        <div class="mt-1">These sample accounts are only for the local classroom demonstration.</div>
                    </div>
                </details>
            </div>
        </div>
    </div>
</div>

<?php include __DIR__ . '/partials/footer.php'; ?>
