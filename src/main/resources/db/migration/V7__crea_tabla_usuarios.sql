CREATE TABLE usuarios (
                          id INT NOT NULL AUTO_INCREMENT,
                          username VARCHAR(100) NOT NULL,
                          password VARCHAR(100) NOT NULL,
                          rol VARCHAR(20) NOT NULL,
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_usuarios_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
