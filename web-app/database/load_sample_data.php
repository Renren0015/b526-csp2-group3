<?php

declare(strict_types=1);

$databasePath = __DIR__ . '/printing_web.sqlite';
$sqlPath = __DIR__ . '/sample_data.sql';

if (!file_exists($databasePath)) {
    echo "Database file not found. Open the website once first so the schema is created.\n";
    exit(1);
}

$pdo = new PDO('sqlite:' . $databasePath);
$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
$orderCount = (int) $pdo->query('SELECT COUNT(*) FROM orders')->fetchColumn();

if ($orderCount > 0) {
    echo "Sample data was not loaded because orders already has records.\n";
    echo "Delete printing_web.sqlite and open the website once if you want a fresh demo database.\n";
    exit(1);
}

$sql = file_get_contents($sqlPath);
if ($sql === false) {
    echo "Could not read sample_data.sql.\n";
    exit(1);
}

$pdo->exec($sql);
echo "Sample showcase data loaded successfully.\n";
