package cl.unab.ae1abpro1

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import cl.unab.ae1abpro1.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    val eventos = mutableListOf<Evento>() // Lista en memoria donde se guardan los eventos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicialización de View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Calendario para seleccionar fechas
        val calendario = Calendar.getInstance()

        // Listener del DatePicker que actualiza el TextView con la fecha seleccionada
        val fechaDate = DatePickerDialog.OnDateSetListener { _, year, month, day ->
            calendario.set(year, month, day)
            actualizarFecha(calendario)
        }

        // Botón que muestra el DatePicker
        binding.botonFecha.setOnClickListener {
            DatePickerDialog(
                this,
                fechaDate,
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Botón que guarda un evento en la lista
        binding.guardar.setOnClickListener {
            val titulo = binding.editTextTitulo.text.toString().trim()
            val descripcion = binding.editTextDescription.text.toString().trim().ifEmpty { "Sin descripción" }
            val fechaString = binding.TextDate.text.toString().trim()

            // Validación de campos antes de guardar
            if (!validarCampos(titulo, fechaString)) return@setOnClickListener

            // Conversión de String a Date
            val fecha = stringToDate(fechaString)!!
            val id = siguienteId()

            // Se agrega el evento a la lista
            eventos.add(Evento(id, titulo, descripcion, fecha))

            // Limpieza de los campos de entrada
            limpiarCampos()
            Toast.makeText(this, "Evento guardado", Toast.LENGTH_SHORT).show()
        }

        // Botón que muestra el próximo evento
        binding.mostrar.setOnClickListener {
            val hoy = Date()

            // Filtrar y ordenar eventos para obtener el más próximo
            val proximoEvento = eventos
                .filter { it.fecha.after(hoy) || it.fecha == hoy }
                .sortedBy { it.fecha }
                .firstOrNull()

            if (proximoEvento == null) {
                Toast.makeText(this, "No hay próximos eventos para mostrar", Toast.LENGTH_SHORT).show()
            } else {
                // Se pasa el evento a MainActivity2 mediante Intent
                val intent = Intent(this, MainActivity2::class.java).apply {
                    putExtra("titulo", proximoEvento.titulo)
                    putExtra("descripcion", proximoEvento.descripcion)
                    putExtra("fecha", proximoEvento.fecha.formatToString())
                }
                startActivity(intent)
            }
        }
    }

    companion object {
        private var siguienteId: Int = 0

        /**
         * Genera un nuevo ID incremental para cada evento.
         * @return Int → el siguiente número de ID.
         */
        fun siguienteId() = ++siguienteId

        // Formato de fecha estándar usado en toda la app
        const val FORMATO_FECHA = "dd-MM-yyyy"
    }

    /**
     * Actualiza el TextView con la fecha seleccionada en el DatePicker.
     * @param calendar → instancia de Calendar con la fecha seleccionada.
     */
    private fun actualizarFecha(calendar: Calendar) {
        val formatoSimple = SimpleDateFormat(FORMATO_FECHA, Locale.ENGLISH)
        binding.TextDate.text = formatoSimple.format(calendar.time)
    }

    /**
     * Convierte un String en un objeto Date.
     * @param dateString → fecha en formato texto ("dd-MM-yyyy").
     * @return Date? → la fecha convertida o null si ocurre un error.
     */
    private fun stringToDate(dateString: String): Date? {
        return try {
            val formatoSimple = SimpleDateFormat(FORMATO_FECHA, Locale.ENGLISH)
            formatoSimple.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Valida que el título y la fecha no estén vacíos y que la fecha sea válida.
     * @param titulo → el título ingresado por el usuario.
     * @param fechaString → la fecha ingresada en formato texto.
     * @return Boolean → true si los datos son válidos, false si hay algún error.
     */
    private fun validarCampos(titulo: String, fechaString: String): Boolean {
        return when {
            titulo.isEmpty() || fechaString.isEmpty() -> {
                Toast.makeText(
                    this,
                    "Debe ingresar un título y seleccionar una fecha",
                    Toast.LENGTH_SHORT
                ).show()
                false
            }

            stringToDate(fechaString) == null -> {
                Toast.makeText(this, "La fecha no es válida", Toast.LENGTH_SHORT).show()
                false
            }

            else -> true
        }
    }

    // Limpia los campos de entrada después de guardar un evento.
    private fun limpiarCampos() {
        binding.editTextTitulo.setText("")
        binding.editTextDescription.setText("")
        binding.TextDate.text = ""
    }

    /**
     * Extensión para formatear un objeto Date a String.
     * @param pattern → formato deseado (por defecto "dd-MM-yyyy").
     * @return String → la fecha formateada.
     */
    fun Date.formatToString(pattern: String = FORMATO_FECHA): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(this)
    }
}
