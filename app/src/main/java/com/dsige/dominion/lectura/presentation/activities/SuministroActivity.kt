package com.dsige.dominion.lectura.presentation.activities

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.dsige.dominion.lectura.helper.setupEdgeToEdge
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.data.local.entity.GrandesClientes
import com.dsige.dominion.lectura.data.local.entity.SuministroCortes
import com.dsige.dominion.lectura.data.local.entity.SuministroLectura
import com.dsige.dominion.lectura.data.local.entity.SuministroReconexion
import com.dsige.dominion.lectura.presentation.viewModel.SuministroViewModel
import com.dsige.dominion.lectura.databinding.ActivitySuministroBinding
import com.dsige.dominion.lectura.helper.Constants.AVISOS
import com.dsige.dominion.lectura.helper.Constants.RECUPEROS
import com.dsige.dominion.lectura.helper.Constants.Services.SERVICES_AVISOS
import com.dsige.dominion.lectura.helper.Constants.Services.SERVICES_RECUPEROS
import com.dsige.dominion.lectura.helper.Constants.Services.SERVICES_TAPAS
import com.dsige.dominion.lectura.helper.Constants.TAPAS
import com.dsige.dominion.lectura.helper.Permission.requestPermissions
import com.dsige.dominion.lectura.helper.Util
import com.dsige.dominion.lectura.presentation.adapters.ClientesAdapter
import com.dsige.dominion.lectura.presentation.adapters.EmptyAdapter
import com.dsige.dominion.lectura.presentation.adapters.SuministroCortesAdapter
import com.dsige.dominion.lectura.presentation.adapters.SuministroLecturaAdapter
import com.dsige.dominion.lectura.presentation.adapters.SuministroReconexionAdapter
import com.dsige.dominion.lectura.presentation.listeners.OnItemClickListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SuministroActivity : AppCompatActivity(), View.OnClickListener {

    private val binding by lazy{
        ActivitySuministroBinding.inflate(layoutInflater)
    }
    override fun onClick(v: View) {
        when (v.id) {
            R.id.fabMap -> startActivity(
                Intent(
                    this, PendingLocationMapsActivity::class.java
                ).putExtra("estado", estado)
            )
        }
    }

    private val suministroViewModel by viewModels<SuministroViewModel>()

    private lateinit var lecturaAdapter: SuministroLecturaAdapter
    private lateinit var corteAdapter: SuministroCortesAdapter
    private lateinit var reconexionAdapter: SuministroReconexionAdapter
    private lateinit var clienteAdapter: ClientesAdapter

    private var estado: Int = 0
    private var nombre: String = ""
    private var ubicacionId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        setContentView(binding.root)
        val b = intent.extras
        if (b != null) {
            estado = b.getInt("estado")
            nombre = b.getString("nombre", "")
            ubicacionId = b.getInt("ubicacionId")
            bindUI()
        }
    }


    private fun bindUI() {

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = nombre
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.itemAnimator = DefaultItemAnimator()
        binding.recyclerView.layoutManager = layoutManager

        when {
            estado <= 2 -> {
                if (estado == 2) {
                    binding.fabMap.visibility = View.VISIBLE
                }
                lecturaAdapter =
                    SuministroLecturaAdapter(object : OnItemClickListener.LecturaListener {
                        override fun onItemClick(s: SuministroLectura, v: View, position: Int) {
                            when (v.id) {
                                R.id.imageViewMap -> {
                                    if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                        startActivity(
                                            Intent(
                                                this@SuministroActivity,
                                                MapsActivity::class.java
                                            )
                                                .putExtra("latitud", s.latitud)
                                                .putExtra("longitud", s.longitud)
                                                .putExtra("title", s.suministro_Numero)
                                        )
                                    } else
                                        suministroViewModel.setError("Este suministro no cuenta con coordenadas")
                                }
                                else -> {
                                    val nombre = if (estado == 1) "Lectura" else "Relectura"
                                    val intent = Intent(
                                        this@SuministroActivity,
                                        FormLecturaActivity::class.java
                                    )
                                    intent.putExtra("orden", s.orden)
                                    intent.putExtra("nombre", nombre)
                                    intent.putExtra("estado", s.estado)
                                    intent.putExtra("ubicacionId", ubicacionId)
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        }
                    })
                binding.recyclerView.adapter = lecturaAdapter

                suministroViewModel.getSuministroLectura(estado, 1, 0).observe(this) {
                    if(it.isEmpty()) {
                        binding.recyclerView.adapter = EmptyAdapter("Sin lecturas pendientes")
                    } else {
                        binding.recyclerView.adapter = lecturaAdapter
                        lecturaAdapter.addItems(it)
                    }
                }
            }
            estado == 3 -> {
                binding.fabMap.visibility = View.VISIBLE
                corteAdapter =
                    SuministroCortesAdapter(object : OnItemClickListener.CorteListener {
                        override fun onItemClick(s: SuministroCortes, v: View, position: Int) {
                            when (v.id) {
                                R.id.imageViewMap -> {
                                    if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                        startActivity(
                                            Intent(
                                                this@SuministroActivity,
                                                MapsActivity::class.java
                                            )
                                                .putExtra("latitud", s.latitud)
                                                .putExtra("longitud", s.longitud)
                                                .putExtra("title", s.suministro_Numero)
                                        )
                                    } else
                                        suministroViewModel.setError("Este suministro no cuenta con coordenadas")
                                }
                                else -> {
                                    if (s.suministro_NoCortar == 1) {
                                        suministroViewModel.setError("Corte Cancelado")
                                    } else {
                                        val intent = Intent(
                                            this@SuministroActivity, FormCorteActivity::class.java
                                        )
                                        intent.putExtra("orden", s.orden)
                                        intent.putExtra("nombre", "Corte")
                                        intent.putExtra("estado", s.estado)
                                        intent.putExtra("ubicacionId", ubicacionId)
                                        startActivity(intent)
                                        finish()
                                    }
                                }
                            }
                        }
                    })
                binding.recyclerView.adapter = corteAdapter

                suministroViewModel.getSuministroCortes(estado, 1).observe(this) {
                    if(it.isEmpty()) {
                        binding.recyclerView.adapter = EmptyAdapter("Sin cortes pendientes")
                    } else {
                        binding.recyclerView.adapter = corteAdapter
                        corteAdapter.addItems(it)
                    }
                }
            }
            estado == 4 -> {
                binding.fabMap.visibility = View.VISIBLE
                reconexionAdapter =
                    SuministroReconexionAdapter(object : OnItemClickListener.ReconexionListener {
                        override fun onItemClick(s: SuministroReconexion, v: View, position: Int) {
                            when (v.id) {
                                R.id.imageViewMap -> {
                                    if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                        startActivity(
                                            Intent(
                                                this@SuministroActivity,
                                                MapsActivity::class.java
                                            )
                                                .putExtra("latitud", s.latitud)
                                                .putExtra("longitud", s.longitud)
                                                .putExtra("title", s.suministro_Numero)
                                        )
                                    } else {
                                        Util.toastMensaje(
                                            this@SuministroActivity,
                                            "Este suministro no cuenta con coordenadas"
                                        )
                                    }
                                }
                                R.id.textViewTelefono -> if (s.telefono.isNotEmpty()){
                                    startActivity(
                                        Intent(
                                            Intent.ACTION_DIAL, Uri.parse("tel:" + s.telefono)
                                        )
                                    )
                                }
                                else -> {
                                    val intent = Intent(
                                        this@SuministroActivity,
                                        FormReconexionActivity::class.java
                                    )
                                    intent.putExtra("orden", s.orden)
                                    intent.putExtra("nombre", "Reconexion")
                                    intent.putExtra("estado", s.estado)
                                    intent.putExtra("ubicacionId", ubicacionId)
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        }
                    })
                binding.recyclerView.adapter = reconexionAdapter
                suministroViewModel.getSuministroReconexion(estado, 1).observe(this) {
                    if(it.isEmpty()) {
                        binding.recyclerView.adapter = EmptyAdapter("Sin reconexiones pendientes")
                    } else {
                        binding.recyclerView.adapter = reconexionAdapter
                        reconexionAdapter.addItems(it)
                    }
                }
            }
            estado == 7 -> {
                clienteAdapter = ClientesAdapter(object : OnItemClickListener.ClientesListener {
                    override fun onItemClick(c: GrandesClientes, v: View, position: Int) {
                        requestPermissions(
                            arrayOf(
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                } else {
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                    Manifest.permission.READ_EXTERNAL_STORAGE
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                                }
                            ),
                            getString(R.string.dialog_accept_permission)
                        ) {
                            startActivity(
                                Intent(this@SuministroActivity, BigClientsActivity::class.java)
                                    .putExtra("clienteId", c.clienteId)
                            )
                        }
                    }
                })
                binding.recyclerView.adapter = clienteAdapter
                suministroViewModel.getGrandesClientes().observe(this) {
                    if(it.isEmpty()) {
                        binding.recyclerView.adapter = EmptyAdapter("Lista de grandes clientes vacía")
                    } else {
                        binding.recyclerView.adapter = clienteAdapter
                        clienteAdapter.addItems(it)
                    }
                }
            }
            estado == TAPAS -> {
                binding.fabMap.visibility = View.VISIBLE
                lecturaAdapter =
                    SuministroLecturaAdapter(object : OnItemClickListener.LecturaListener {
                        override fun onItemClick(s: SuministroLectura, v: View, position: Int) {
                            when (v.id) {
                                R.id.imageViewMap -> {
                                    if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                        startActivity(
                                            Intent(
                                                this@SuministroActivity,
                                                MapsActivity::class.java
                                            )
                                                .putExtra("latitud", s.latitud)
                                                .putExtra("longitud", s.longitud)
                                                .putExtra("title", s.suministro_Numero)
                                        )
                                    } else {
                                        Util.toastMensaje(
                                            this@SuministroActivity,
                                            "Este suministro no cuenta con coordenadas"
                                        )
                                    }
                                }
                                else -> {
                                    val intent = Intent(
                                        this@SuministroActivity,
                                        FormLecturaActivity::class.java
                                    )
                                    intent.putExtra("orden", s.orden)
                                    intent.putExtra("nombre", SERVICES_TAPAS)
                                    intent.putExtra("estado", estado)
                                    intent.putExtra("ubicacionId", ubicacionId)
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        }
                    })
                binding.recyclerView.adapter = lecturaAdapter
                suministroViewModel.getSuministroTapas(estado.toString(), 1).observe(this) {
                    if(it.isEmpty()) {
                        binding.recyclerView.adapter = EmptyAdapter("No hay tapas pendientes")
                    } else {
                        binding.recyclerView.adapter = lecturaAdapter
                        lecturaAdapter.addItems(it)
                    }
                }
            }
            estado == RECUPEROS -> {
                lecturaAdapter =
                    SuministroLecturaAdapter(object : OnItemClickListener.LecturaListener {
                        override fun onItemClick(s: SuministroLectura, v: View, position: Int) {
                            when (v.id) {
                                R.id.imageViewMap -> {
                                    if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                        startActivity(
                                            Intent(
                                                this@SuministroActivity,
                                                MapsActivity::class.java
                                            )
                                                .putExtra("latitud", s.latitud)
                                                .putExtra("longitud", s.longitud)
                                                .putExtra("title", s.suministro_Numero)
                                        )
                                    } else {
                                        Util.toastMensaje(
                                            this@SuministroActivity,
                                            "Este suministro no cuenta con coordenadas"
                                        )
                                    }
                                }
                                else -> {
                                    val intent = Intent(
                                        this@SuministroActivity,
                                        FormLecturaActivity::class.java
                                    )
                                    intent.putExtra("orden", s.orden)
                                    intent.putExtra("nombre", SERVICES_RECUPEROS)
                                    intent.putExtra("estado", estado)
                                    intent.putExtra("ubicacionId", ubicacionId)
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        }
                    })
                binding.recyclerView.adapter = lecturaAdapter
                suministroViewModel.getSuministroRecuperos(estado.toString(), 1).observe(this) {
                    if(it.isEmpty()) {
                        binding.recyclerView.adapter = EmptyAdapter("No hay recuperos pendientes")
                    } else {
                        binding.recyclerView.adapter = lecturaAdapter
                        lecturaAdapter.addItems(it)
                    }
                }
            }

            estado == AVISOS -> {
                lecturaAdapter =
                    SuministroLecturaAdapter(object : OnItemClickListener.LecturaListener {
                        override fun onItemClick(s: SuministroLectura, v: View, position: Int) {
                            when (v.id) {
                                R.id.imageViewMap -> {
                                    if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                        startActivity(
                                            Intent(
                                                this@SuministroActivity,
                                                MapsActivity::class.java
                                            )
                                                .putExtra("latitud", s.latitud)
                                                .putExtra("longitud", s.longitud)
                                                .putExtra("title", s.suministro_Numero)
                                        )
                                    } else {
                                        Util.toastMensaje(
                                            this@SuministroActivity,
                                            "Este suministro no cuenta con coordenadas"
                                        )
                                    }
                                }
                                else -> {
                                    val intent = Intent(
                                        this@SuministroActivity,
                                        FormLecturaActivity::class.java
                                    )
                                    intent.putExtra("orden", s.orden)
                                    intent.putExtra("nombre", SERVICES_AVISOS)
                                    intent.putExtra("estado", estado)
                                    intent.putExtra("ubicacionId", ubicacionId)
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        }
                    })
                binding.recyclerView.adapter = lecturaAdapter
                suministroViewModel.getSuministroAvisos(estado.toString(), 1).observe(this) {
                    if(it.isEmpty()) {
                        binding.recyclerView.adapter = EmptyAdapter("No hay avisos pendientes")
                    } else {
                        binding.recyclerView.adapter = lecturaAdapter
                        lecturaAdapter.addItems(it)
                    }
                }
            }
            else -> {
                lecturaAdapter =
                    SuministroLecturaAdapter(object : OnItemClickListener.LecturaListener {
                        override fun onItemClick(s: SuministroLectura, v: View, position: Int) {
                            when (v.id) {
                                R.id.imageViewMap -> {
                                    if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                        startActivity(
                                            Intent(
                                                this@SuministroActivity,
                                                MapsActivity::class.java
                                            )
                                                .putExtra("latitud", s.latitud)
                                                .putExtra("longitud", s.longitud)
                                                .putExtra("title", s.suministro_Numero)
                                        )
                                    } else {
                                        Util.toastMensaje(
                                            this@SuministroActivity,
                                            "Este suministro no cuenta con coordenadas"
                                        )
                                    }
                                }
                                else -> {
                                    val nombre = when (estado) {
                                        6 -> "Lectura Observadas"
                                        7 -> "Lectura Manuales"
                                        8 -> "Tapas abiertas"
                                        else -> ""
                                    }
                                    val intent = Intent(
                                        this@SuministroActivity,
                                        FormLecturaActivity::class.java
                                    )
                                    intent.putExtra("orden", s.orden)
                                    intent.putExtra("nombre", nombre)
                                    intent.putExtra("estado", estado)
                                    intent.putExtra("ubicacionId", ubicacionId)
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        }
                    })
                binding.recyclerView.adapter = lecturaAdapter
                val suministrosLectura = when (estado) {
                    6 -> suministroViewModel.getSuministroLectura(1, 1, 1)
                    8 -> suministroViewModel.getSuministroLectura(1, 1, 0)
                    else -> null
                }
                suministrosLectura?.observe(this) {
                    if(it.isEmpty()) {
                        binding.recyclerView.adapter = EmptyAdapter("No hay lecturas pendientes")
                    } else {
                        binding.recyclerView.adapter = lecturaAdapter
                        lecturaAdapter.addItems(it)
                    }

                }
            }
        }

        suministroViewModel.mensajeError.observe(this) {
            Util.toastMensaje(this, it)
        }

        binding.fabMap.setOnClickListener(this)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.search, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_search -> {
                val searchView = item.actionView as SearchView
                search(searchView)
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun search(searchView: SearchView) {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String): Boolean {
                when {
                    estado <= 2 -> lecturaAdapter.getFilter().filter(newText)
                    estado == 9 -> lecturaAdapter.getFilter().filter(newText)
                    estado == 3 -> corteAdapter.getFilter().filter(newText)
                    estado == 4 -> reconexionAdapter.getFilter().filter(newText)
                    estado == 6 || estado == 7 -> lecturaAdapter.getFilter().filter(newText)
                }
                return true
            }
        })
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish()
        }
        return super.onKeyDown(keyCode, event)
    }
}