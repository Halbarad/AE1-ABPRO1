package cl.unab.ae1abpro1

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import cl.unab.ae1abpro1.databinding.ActivityMain2Binding

class MainActivity2 : AppCompatActivity() {

    // View Binding para acceder a las vistas definidas en activity_main2.xml
    private lateinit var binding: ActivityMain2Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicialización de View Binding
        binding = ActivityMain2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        // Recuperación de los datos enviados desde MainActivity mediante Intent
        val titulo = intent.getStringExtra("titulo")
        val descripcion = intent.getStringExtra("descripcion")
        val fecha = intent.getStringExtra("fecha")

        // Mostrar los valores recibidos en los TextView correspondientes
        binding.textViewTitulo.text = titulo ?: "Sin título"
        binding.textViewDescripcion.text = descripcion ?: "Sin descripción"
        binding.textViewFecha.text = fecha ?: "Sin fecha"

        // Acción del botón "Regresar".
        binding.botonRegresar.setOnClickListener {
            // Cierra la Activity actual y vuelve a MainActivity
            finish()
        }
    }
}
