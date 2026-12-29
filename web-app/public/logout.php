<?php

declare(strict_types=1);

require_once dirname(__DIR__) . '/src/bootstrap.php';

unset($_SESSION['user']);
session_regenerate_id(true);
flash('info', 'You have been logged out.');
redirect('/index.php');
