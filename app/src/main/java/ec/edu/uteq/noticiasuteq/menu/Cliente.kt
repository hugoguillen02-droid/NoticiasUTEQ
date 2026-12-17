package ec.edu.uteq.noticiasuteq.menu

/** Datos de ejemplo de la sección Clientes. */
data class Cliente(
    val nombre: String,
    val tipo: String,
    val correo: String,
    val telefono: String,
    val ciudad: String
) {
    val inicial: String get() = nombre.take(1).uppercase()

    companion object {
        val ejemplos = listOf(
            Cliente("María Fernanda Vera", "Estudiante · Ingeniería de Software", "mvera@uteq.edu.ec", "0991234567", "Quevedo"),
            Cliente("Carlos Andrés Mora", "Docente · Facultad de Ciencias de la Computación", "cmora@uteq.edu.ec", "0987654321", "Buena Fe"),
            Cliente("Lucía Montenegro", "Egresada · Agronomía", "lmontenegro@uteq.edu.ec", "0962223344", "Valencia"),
            Cliente("José Luis Bravo", "Personal administrativo", "jbravo@uteq.edu.ec", "0975556677", "Mocache")
        )
    }
}
