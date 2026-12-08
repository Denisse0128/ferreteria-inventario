-- Ejecutar DESPUES de ferreteria_inventario.sql
-- Reemplace mi_usuario y MiClave123* por los suyos (no subir su clave a GitHub)
USE master;
GO
IF SUSER_ID('mi_usuario') IS NULL
    CREATE LOGIN mi_usuario WITH PASSWORD = 'MiClave123*';
GO
USE ferreteria_inventario;
GO
IF USER_ID('mi_usuario') IS NULL
    CREATE USER mi_usuario FOR LOGIN mi_usuario;
GO
ALTER ROLE db_datareader ADD MEMBER mi_usuario;
ALTER ROLE db_datawriter ADD MEMBER mi_usuario;
GRANT UPDATE ON OBJECT::seq_producto TO mi_usuario;
GO