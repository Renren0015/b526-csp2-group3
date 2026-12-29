<?php

declare(strict_types=1);

if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}

require_once __DIR__ . '/helpers.php';
require_once __DIR__ . '/Database.php';
require_once __DIR__ . '/UserRepository.php';
require_once __DIR__ . '/AuthService.php';
require_once __DIR__ . '/OrderRepository.php';
require_once __DIR__ . '/OrderFormValidator.php';
require_once __DIR__ . '/ServiceFormValidator.php';

$databasePath = dirname(__DIR__) . '/database/printing_web.sqlite';
$pdo = Database::connection($databasePath);
$userRepository = new UserRepository($pdo);
$authService = new AuthService($userRepository, dirname(__DIR__) . '/database/mail_outbox.log');
$orderRepository = new OrderRepository($pdo);
