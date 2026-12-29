<?php

declare(strict_types=1);

final class Database
{
    private static ?PDO $pdo = null;

    public static function connection(string $databasePath): PDO
    {
        if (self::$pdo instanceof PDO) {
            return self::$pdo;
        }

        $databaseDirectory = dirname($databasePath);
        if (!is_dir($databaseDirectory)) {
            mkdir($databaseDirectory, 0775, true);
        }

        self::$pdo = new PDO('sqlite:' . $databasePath);
        self::$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        self::$pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
        self::$pdo->exec('PRAGMA foreign_keys = ON');

        self::initialize(self::$pdo);
        return self::$pdo;
    }

    private static function initialize(PDO $pdo): void
    {
        $pdo->exec(
            'CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL COLLATE NOCASE UNIQUE,
                email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL CHECK (role IN (\'ADMIN\', \'STAFF\')),
                email_verified_at TEXT NOT NULL,
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            )'
        );

        $pdo->exec(
            'CREATE TABLE IF NOT EXISTS pending_registrations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL COLLATE NOCASE,
                email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                password_hash TEXT NOT NULL,
                verification_code_hash TEXT NOT NULL,
                expires_at INTEGER NOT NULL,
                attempts INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            )'
        );

        $pdo->exec(
            'CREATE TABLE IF NOT EXISTS customers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                contact_number TEXT NOT NULL,
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            )'
        );

        $pdo->exec(
            'CREATE TABLE IF NOT EXISTS services (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL COLLATE NOCASE UNIQUE,
                base_price NUMERIC NOT NULL,
                base_cost NUMERIC NOT NULL
            )'
        );

        $pdo->exec(
            'CREATE TABLE IF NOT EXISTS service_options (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                service_id INTEGER NOT NULL,
                option_type TEXT NOT NULL CHECK (option_type IN (\'SIZE\', \'MATERIAL\', \'PRINT_TYPE\')),
                name TEXT NOT NULL,
                add_price NUMERIC NOT NULL DEFAULT 0,
                add_cost NUMERIC NOT NULL DEFAULT 0,
                UNIQUE (service_id, option_type, name),
                FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE
            )'
        );

        $pdo->exec(
            'CREATE TABLE IF NOT EXISTS orders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                service_id INTEGER NOT NULL,
                size_option_id INTEGER NOT NULL,
                material_option_id INTEGER NOT NULL,
                print_option_id INTEGER NOT NULL,
                quantity INTEGER NOT NULL,
                unit_price NUMERIC NOT NULL,
                unit_cost NUMERIC NOT NULL,
                total_amount NUMERIC NOT NULL,
                status TEXT NOT NULL DEFAULT \'PENDING\' CHECK (status IN (\'PENDING\', \'PRINTING\', \'READY\', \'CLAIMED\')),
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (customer_id) REFERENCES customers(id),
                FOREIGN KEY (user_id) REFERENCES users(id),
                FOREIGN KEY (service_id) REFERENCES services(id),
                FOREIGN KEY (size_option_id) REFERENCES service_options(id),
                FOREIGN KEY (material_option_id) REFERENCES service_options(id),
                FOREIGN KEY (print_option_id) REFERENCES service_options(id)
            )'
        );

        $pdo->exec(
            'CREATE TABLE IF NOT EXISTS payments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                amount NUMERIC NOT NULL,
                paid_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id)
            )'
        );

        self::seedUsers($pdo);
        self::seedCatalog($pdo);
    }

    private static function seedUsers(PDO $pdo): void
    {
        $count = (int) $pdo->query('SELECT COUNT(*) FROM users')->fetchColumn();
        if ($count > 0) {
            return;
        }

        $insert = $pdo->prepare(
            'INSERT INTO users (id, username, email, password_hash, role, email_verified_at)
             VALUES (:id, :username, :email, :password_hash, :role, CURRENT_TIMESTAMP)'
        );

        $users = [
            [1, 'owner', 'owner@example.com', 'admin123', 'ADMIN'],
            [2, 'staff01', 'staff01@example.com', 'staff123', 'STAFF'],
        ];

        foreach ($users as $user) {
            $insert->execute([
                ':id' => $user[0],
                ':username' => $user[1],
                ':email' => $user[2],
                ':password_hash' => password_hash($user[3], PASSWORD_DEFAULT),
                ':role' => $user[4],
            ]);
        }
    }

    private static function seedCatalog(PDO $pdo): void
    {
        $serviceCount = (int) $pdo->query('SELECT COUNT(*) FROM services')->fetchColumn();
        if ($serviceCount === 0) {
            $insertService = $pdo->prepare(
                'INSERT INTO services (id, name, base_price, base_cost)
                 VALUES (:id, :name, :base_price, :base_cost)'
            );
            $services = [
                [1, 'T-Shirt', 150.00, 100.00],
                [2, 'Mug', 150.00, 90.00],
                [3, 'Sticker', 3.00, 1.50],
            ];
            foreach ($services as $service) {
                $insertService->execute([
                    ':id' => $service[0],
                    ':name' => $service[1],
                    ':base_price' => $service[2],
                    ':base_cost' => $service[3],
                ]);
            }
        }

        $optionCount = (int) $pdo->query('SELECT COUNT(*) FROM service_options')->fetchColumn();
        if ($optionCount > 0) {
            return;
        }

        $insertOption = $pdo->prepare(
            'INSERT INTO service_options (id, service_id, option_type, name, add_price, add_cost)
             VALUES (:id, :service_id, :option_type, :name, :add_price, :add_cost)'
        );
        $options = [
            [1, 1, 'SIZE', 'Large', 0.00, 0.00],
            [2, 1, 'MATERIAL', 'Cotton', 0.00, 0.00],
            [3, 1, 'PRINT_TYPE', 'DTF', 50.00, 30.00],
            [4, 2, 'SIZE', '11oz', 0.00, 0.00],
            [5, 2, 'MATERIAL', 'Ceramic', 0.00, 0.00],
            [6, 2, 'PRINT_TYPE', 'Sublimation', 0.00, 0.00],
            [7, 3, 'SIZE', '2x2 in', 0.00, 0.00],
            [8, 3, 'MATERIAL', 'Vinyl', 0.00, 0.00],
            [9, 3, 'PRINT_TYPE', 'Print and Cut', 0.00, 0.00],
        ];
        foreach ($options as $option) {
            $insertOption->execute([
                ':id' => $option[0],
                ':service_id' => $option[1],
                ':option_type' => $option[2],
                ':name' => $option[3],
                ':add_price' => $option[4],
                ':add_cost' => $option[5],
            ]);
        }
    }
}
