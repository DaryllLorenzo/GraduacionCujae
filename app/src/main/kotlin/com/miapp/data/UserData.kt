package com.miapp.data

/**
 * Datos hardcodeados de los usuarios del evento.
 * Este es el set fijo que se restaura al reiniciar los seeders.
 * Para agregar o modificar usuarios, editar esta lista y recompilar.
 */
object UserData {

    data class UserSeed(val consecutivo: Int, val uuid: String)

    val USERS = listOf(
        UserSeed(1, "a1b2c3d4-e5f6-7890-abcd-ef1234567890"),
        UserSeed(2, "b2c3d4e5-f6a7-8901-bcde-f01234567891"),
        UserSeed(3, "c3d4e5f6-a7b8-9012-cdef-012345678912"),
        UserSeed(4, "d4e5f6a7-b8c9-0123-defa-123456789023"),
        UserSeed(5, "e5f6a7b8-c9d0-1234-efab-234567890134"),
        UserSeed(6, "f6a7b8c9-d0e1-2345-fabc-345678901245"),
        UserSeed(7, "a7b8c9d0-e1f2-3456-abcd-456789012356"),
        UserSeed(8, "b8c9d0e1-f2a3-4567-bcde-567890123467"),
        UserSeed(9, "c9d0e1f2-a3b4-5678-cdef-678901234578"),
        UserSeed(10, "d0e1f2a3-b4c5-6789-defa-789012345689")
    )
}
