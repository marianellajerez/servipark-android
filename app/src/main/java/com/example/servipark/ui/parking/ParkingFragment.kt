package com.example.servipark.ui.parking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.servipark.data.model.TicketResponse
import com.example.servipark.data.model.TipoVehiculo
import com.example.servipark.data.repository.SessionManager
import com.example.servipark.databinding.DialogTicketBinding
import com.example.servipark.databinding.FragmentParkingBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class ParkingFragment : Fragment() {

    private var _binding: FragmentParkingBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private val viewModel: ParkingViewModel by viewModels()

    private var tiposVehiculoList: List<TipoVehiculo> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentParkingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        setupListeners()
        observeViewModel()

        // Cargar tipos de vehículo
        viewModel.cargarTiposVehiculo(sessionManager.getBearerToken())
    }

    private fun setupListeners() {
        binding.btnRegistrarIngreso.setOnClickListener {
            val placa = binding.etPlacaIngreso.text.toString().trim()
            val selectedPosition = binding.spinnerTipoVehiculo.selectedItemPosition

            if (selectedPosition >= 0 && tiposVehiculoList.isNotEmpty()) {
                val tipoVehiculo = tiposVehiculoList[selectedPosition]
                viewModel.registrarIngreso(
                    sessionManager.getBearerToken(),
                    placa,
                    tipoVehiculo.idTipoVehiculo
                )
            } else {
                Toast.makeText(context, "Seleccione un tipo de vehículo", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnRegistrarSalida.setOnClickListener {
            val placa = binding.etPlacaSalida.text.toString().trim()
            viewModel.registrarSalida(sessionManager.getBearerToken(), placa)
        }
    }

    private fun observeViewModel() {
        viewModel.tiposVehiculo.observe(viewLifecycleOwner) { tipos ->
            tiposVehiculoList = tipos
            val nombresTipos = tipos.map { "${it.nombre} - $${it.valorPorMinutoVigente}/min" }
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                nombresTipos
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerTipoVehiculo.adapter = adapter
        }

        viewModel.ingresoState.observe(viewLifecycleOwner) { state ->
            handleParkingState(state, isIngreso = true)
        }

        viewModel.salidaState.observe(viewLifecycleOwner) { state ->
            handleParkingState(state, isIngreso = false)
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun handleParkingState(state: ParkingState, isIngreso: Boolean) {
        when (state) {
            is ParkingState.Loading -> {
                binding.progressBar.visibility = View.VISIBLE
            }
            is ParkingState.Success -> {
                binding.progressBar.visibility = View.GONE
                showTicketDialog(state.ticket, isIngreso)

                // Limpiar campos
                if (isIngreso) {
                    binding.etPlacaIngreso.text?.clear()
                    viewModel.clearIngresoState()
                } else {
                    binding.etPlacaSalida.text?.clear()
                    viewModel.clearSalidaState()
                }
            }
            is ParkingState.Error -> {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()

                if (isIngreso) {
                    viewModel.clearIngresoState()
                } else {
                    viewModel.clearSalidaState()
                }
            }
            is ParkingState.Idle -> {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun showTicketDialog(ticket: TicketResponse, isIngreso: Boolean) {
        val dialogBinding = DialogTicketBinding.inflate(layoutInflater)

        dialogBinding.apply {
            tvDialogTitle.text = if (isIngreso) "✅ Ingreso Registrado" else "💵 Cobro Realizado"
            tvTicketId.text = "Ticket #${ticket.idTicket}"
            tvPlaca.text = "Placa: ${ticket.placaVehiculo}"
            tvTipoVehiculo.text = "Vehículo: ${ticket.tipoVehiculo}"
            tvFechaIngreso.text = "Ingreso: ${formatDate(ticket.fechaIngreso)}"
            tvTarifa.text = "Tarifa: ${formatCurrency(ticket.valorPorMinutoTarifa)}/min"

            if (!isIngreso && ticket.fechaSalida != null) {
                tvFechaSalida.visibility = View.VISIBLE
                tvFechaSalida.text = "Salida: ${formatDate(ticket.fechaSalida)}"

                divider2.visibility = View.VISIBLE
                tvTotal.visibility = View.VISIBLE
                tvTotal.text = "TOTAL: ${formatCurrency(ticket.valorTotal ?: 0.0)}"
            }
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .setPositiveButton("Aceptar", null)
            .show()
    }

    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")
            val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

    private fun formatCurrency(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("es", "CO"))
        return format.format(amount)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

