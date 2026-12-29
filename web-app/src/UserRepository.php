<?php

declare(strict_types=1);

final class UserRepository
{
    public function __construct(private PDO $pdo)
    {
    }

    public function findByLogin(string $login): ?array
    {
        $statement = $this->pdo->prepare(
            'SELECT id, username, email, password_hash, role, email_verified_at, created_at
             FROM users
             WHERE username = :login OR email = :login
             LIMIT 1'
        );
        $statement->execute([':login' => $login]);
        $user = $statement->fetch();
        return $user === false ? null : $user;
    }

    public function usernameExists(string $username): bool
    {
        $statement = $this->pdo->prepare('SELECT 1 FROM users WHERE username = :username LIMIT 1');
        $statement->execute([':username' => $username]);
        return (bool) $statement->fetchColumn();
    }

    public function emailExists(string $email): bool
    {
        $statement = $this->pdo->prepare('SELECT 1 FROM users WHERE email = :email LIMIT 1');
        $statement->execute([':email' => $email]);
        return (bool) $statement->fetchColumn();
    }

    public function pendingUsernameExists(string $username): bool
    {
        $statement = $this->pdo->prepare('SELECT 1 FROM pending_registrations WHERE username = :username LIMIT 1');
        $statement->execute([':username' => $username]);
        return (bool) $statement->fetchColumn();
    }

    public function createUser(string $username, string $email, string $passwordHash, string $role = 'STAFF'): array
    {
        $statement = $this->pdo->prepare(
            'INSERT INTO users (username, email, password_hash, role, email_verified_at)
             VALUES (:username, :email, :password_hash, :role, CURRENT_TIMESTAMP)'
        );
        $statement->execute([
            ':username' => $username,
            ':email' => $email,
            ':password_hash' => $passwordHash,
            ':role' => $role,
        ]);

        return [
            'id' => (int) $this->pdo->lastInsertId(),
            'username' => $username,
            'email' => $email,
            'role' => $role,
        ];
    }

    public function replacePendingRegistration(
        string $username,
        string $email,
        string $passwordHash,
        string $verificationCodeHash,
        int $expiresAt
    ): void {
        $this->pdo->beginTransaction();
        try {
            $delete = $this->pdo->prepare('DELETE FROM pending_registrations WHERE email = :email');
            $delete->execute([':email' => $email]);

            $insert = $this->pdo->prepare(
                'INSERT INTO pending_registrations
                    (username, email, password_hash, verification_code_hash, expires_at, attempts)
                 VALUES
                    (:username, :email, :password_hash, :verification_code_hash, :expires_at, 0)'
            );
            $insert->execute([
                ':username' => $username,
                ':email' => $email,
                ':password_hash' => $passwordHash,
                ':verification_code_hash' => $verificationCodeHash,
                ':expires_at' => $expiresAt,
            ]);
            $this->pdo->commit();
        } catch (Throwable $exception) {
            $this->pdo->rollBack();
            throw $exception;
        }
    }

    public function deleteExpiredPendingRegistrations(int $now): void
    {
        $statement = $this->pdo->prepare('DELETE FROM pending_registrations WHERE expires_at < :now');
        $statement->execute([':now' => $now]);
    }

    public function findPendingByEmail(string $email): ?array
    {
        $statement = $this->pdo->prepare(
            'SELECT id, username, email, password_hash, verification_code_hash, expires_at, attempts, created_at
             FROM pending_registrations
             WHERE email = :email
             LIMIT 1'
        );
        $statement->execute([':email' => $email]);
        $pending = $statement->fetch();
        return $pending === false ? null : $pending;
    }

    public function incrementPendingAttempts(int $pendingId): void
    {
        $statement = $this->pdo->prepare(
            'UPDATE pending_registrations
             SET attempts = attempts + 1
             WHERE id = :id'
        );
        $statement->execute([':id' => $pendingId]);
    }

    public function deletePendingRegistration(int $pendingId): void
    {
        $statement = $this->pdo->prepare('DELETE FROM pending_registrations WHERE id = :id');
        $statement->execute([':id' => $pendingId]);
    }

    public function getUsers(): array
    {
        return $this->pdo->query(
            'SELECT id, username, email, role, email_verified_at, created_at
             FROM users
             ORDER BY id ASC'
        )->fetchAll();
    }

    public function countPendingRegistrations(): int
    {
        return (int) $this->pdo->query('SELECT COUNT(*) FROM pending_registrations')->fetchColumn();
    }
}
