package javabook.usuarios;

// Um enum reúne os papéis que uma conta pode ter.
// Usar um enum, e não um texto livre, impede valores inválidos como "admim" (RF03).
public enum PapelUsuario {
    // Conta criada pelo cadastro público. Reserva, renova e consulta o próprio histórico.
    LEITOR,
    // Funcionário da biblioteca. Registra retiradas e devoluções no balcão.
    OPERADOR,
    // Administrador. Pode tudo o que o operador pode, cadastra o catálogo e vê os relatórios.
    ADMIN
}