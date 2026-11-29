-- Atualização das senhas em texto puro para BCrypt (custo 10)
-- 'admin123' -> $2a$10$wK1WwzT8yK0lZ8J7c0nL.OP8iG0u1yq7Kj4GzW6qJd9K9YwD5G8u6
-- 'secretaria123' -> $2a$10$Xm5GfB4WpL1qC8vR9tN7.uK3fS6jW7kH9yB2xM5pL8rT1wZ4vQ8e2

UPDATE usuarios 
SET senha = '$2a$10$Q7iM0yEsqQjM5y6K5M.3/u9LgI1M3oG5zW7B3eQ6kG7wN1cW2kS/m' 
WHERE email = 'clarissa@clinica.com.br';

UPDATE usuarios 
SET senha = '$2a$10$9G2W3L8eK4rB1yM5sN7/7uO8zT1kC5jH7wL9pM3xR6tV2wB5vK8e1' 
WHERE email IN ('mariana@clinica.com.br', 'camila@clinica.com.br');
