<?php
$user = current_user();
$currentPage = basename((string) $_SERVER['PHP_SELF']);
$pageTitle = $pageTitle ?? 'Digital Printing Order and Costing System';
?>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="Local demo website for a digital printing order and costing system.">
    <title><?= e($pageTitle) ?></title>
    <link rel="stylesheet" href="/assets/vendor/bootstrap.min.css">
    <link rel="stylesheet" href="/assets/app.css">
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark app-navbar shadow-sm">
    <div class="container">
        <a class="navbar-brand fw-bold" href="/index.php">
            <span class="brand-mark">DP</span> Printing System
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNavbar" aria-controls="mainNavbar" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="mainNavbar">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item"><a class="nav-link <?= $currentPage === 'index.php' ? 'active' : '' ?>" href="/index.php">Home</a></li>
                <li class="nav-item"><a class="nav-link <?= $currentPage === 'order.php' ? 'active' : '' ?>" href="/order.php">Order Form</a></li>
                <?php if ($user !== null): ?>
                    <li class="nav-item"><a class="nav-link <?= $currentPage === 'orders.php' ? 'active' : '' ?>" href="/orders.php">Orders</a></li>
                    <li class="nav-item"><a class="nav-link <?= $currentPage === 'services.php' ? 'active' : '' ?>" href="/services.php">Services</a></li>
                    <?php if (($user['role'] ?? '') === 'ADMIN'): ?>
                        <li class="nav-item"><a class="nav-link <?= $currentPage === 'users.php' ? 'active' : '' ?>" href="/users.php">Users</a></li>
                        <li class="nav-item"><a class="nav-link <?= $currentPage === 'reports.php' ? 'active' : '' ?>" href="/reports.php">Reports</a></li>
                    <?php endif; ?>
                <?php endif; ?>
            </ul>
            <div class="d-flex align-items-lg-center gap-2 flex-column flex-lg-row">
                <?php if ($user !== null): ?>
                    <span class="navbar-text text-light small">
                        <?= e($user['username']) ?>
                        <span class="badge role-badge"><?= e($user['role']) ?></span>
                    </span>
                    <a class="btn btn-outline-light btn-sm" href="/logout.php">Logout</a>
                <?php else: ?>
                    <a class="btn btn-outline-light btn-sm" href="/login.php">Login</a>
                    <a class="btn btn-warning btn-sm" href="/register.php">Register</a>
                <?php endif; ?>
            </div>
        </div>
    </div>
</nav>

<main class="container py-4 py-lg-5">
    <?php foreach (consume_flash() as $flashMessage): ?>
        <div class="alert alert-<?= e($flashMessage['type']) ?> alert-dismissible fade show" role="alert">
            <?= $flashMessage['message'] ?>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    <?php endforeach; ?>
