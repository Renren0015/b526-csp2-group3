<?php

declare(strict_types=1);

final class AuthService
{
    private const CODE_EXPIRY_SECONDS = 600;
    private const MAX_CODE_ATTEMPTS = 5;

    public function __construct(
        private UserRepository $users,
        private string $outboxPath
    ) {
    }

    public function validateRegistration(string $username, string $email, string $password, string $confirmPassword): array
    {
        $this->users->deleteExpiredPendingRegistrations(time());
        $errors = [];
        $username = trim($username);
        $email = trim($email);

        if ($username === '') {
            $errors['username'] = 'Username is required.';
        } elseif (!preg_match('/^[A-Za-z0-9_]{3,30}$/', $username)) {
            $errors['username'] = 'Username must be 3 to 30 characters and use only letters, numbers, or underscores.';
        } else {
            $pendingForEmail = $email !== '' ? $this->users->findPendingByEmail($email) : null;
            $samePendingRegistration = $pendingForEmail !== null
                && strcasecmp((string) $pendingForEmail['username'], $username) === 0;

            if ($this->users->usernameExists($username)
                || ($this->users->pendingUsernameExists($username) && !$samePendingRegistration)) {
                $errors['username'] = 'That username is already taken or pending verification.';
            }
        }

        if ($email === '') {
            $errors['email'] = 'Email address is required.';
        } elseif (!filter_var($email, FILTER_VALIDATE_EMAIL) || strlen($email) > 120) {
            $errors['email'] = 'Enter a valid email address.';
        } elseif ($this->users->emailExists($email)) {
            $errors['email'] = 'That email address is already registered.';
        }

        if ($password === '') {
            $errors['password'] = 'Password is required.';
        } elseif (strlen($password) < 8) {
            $errors['password'] = 'Password must be at least 8 characters.';
        } elseif (!preg_match('/[A-Za-z]/', $password) || !preg_match('/[0-9]/', $password)) {
            $errors['password'] = 'Password must contain at least one letter and one number.';
        }

        if ($confirmPassword !== $password) {
            $errors['confirm_password'] = 'Password confirmation does not match.';
        }

        return [
            'errors' => $errors,
            'data' => [
                'username' => $username,
                'email' => $email,
            ],
        ];
    }

    public function startRegistration(string $username, string $email, string $password): array
    {
        $code = (string) random_int(100000, 999999);
        $passwordHash = password_hash($password, PASSWORD_DEFAULT);
        $codeHash = password_hash($code, PASSWORD_DEFAULT);
        $expiresAt = time() + self::CODE_EXPIRY_SECONDS;

        $this->users->replacePendingRegistration($username, $email, $passwordHash, $codeHash, $expiresAt);
        $this->writeDemoEmail($email, $username, $code);

        return [
            'email' => $email,
            'expires_at' => $expiresAt,
            'demo_code' => $code,
        ];
    }

    public function verifyRegistration(string $email, string $code): array
    {
        $email = trim($email);
        $code = trim($code);
        $pending = $this->users->findPendingByEmail($email);

        if ($pending === null) {
            return ['success' => false, 'error' => 'No pending registration was found for that email address.'];
        }

        if ((int) $pending['expires_at'] < time()) {
            $this->users->deletePendingRegistration((int) $pending['id']);
            return ['success' => false, 'error' => 'The verification code has expired. Please register again.'];
        }

        if ((int) $pending['attempts'] >= self::MAX_CODE_ATTEMPTS) {
            $this->users->deletePendingRegistration((int) $pending['id']);
            return ['success' => false, 'error' => 'Too many incorrect attempts. Please register again.'];
        }

        if (!password_verify($code, (string) $pending['verification_code_hash'])) {
            $this->users->incrementPendingAttempts((int) $pending['id']);
            return ['success' => false, 'error' => 'Incorrect verification code.'];
        }

        $user = $this->users->createUser(
            (string) $pending['username'],
            (string) $pending['email'],
            (string) $pending['password_hash'],
            'STAFF'
        );
        $this->users->deletePendingRegistration((int) $pending['id']);

        return ['success' => true, 'user' => $user];
    }

    public function attemptLogin(string $login, string $password): ?array
    {
        $user = $this->users->findByLogin(trim($login));
        if ($user === null || !password_verify($password, (string) $user['password_hash'])) {
            return null;
        }

        return [
            'id' => (int) $user['id'],
            'username' => $user['username'],
            'email' => $user['email'],
            'role' => $user['role'],
        ];
    }

    private function writeDemoEmail(string $email, string $username, string $code): void
    {
        $outboxDirectory = dirname($this->outboxPath);
        if (!is_dir($outboxDirectory)) {
            mkdir($outboxDirectory, 0775, true);
        }

        $message = str_repeat('=', 72) . PHP_EOL
            . '[' . date('Y-m-d H:i:s') . '] Demo verification email' . PHP_EOL
            . 'To: ' . $email . PHP_EOL
            . 'Username: ' . $username . PHP_EOL
            . 'Verification code: ' . $code . PHP_EOL
            . 'This is a local demo outbox. In production, this message should be sent through SMTP.' . PHP_EOL
            . PHP_EOL;

        file_put_contents($this->outboxPath, $message, FILE_APPEND | LOCK_EX);
    }
}
