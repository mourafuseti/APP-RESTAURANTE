package com.example.atendimento.ui.mesas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.atendimento.R
import com.example.atendimento.data.entity.Mesa
import com.example.atendimento.data.entity.StatusMesa
import com.example.atendimento.databinding.ItemMesaBinding

class MesaAdapter(
    private val onClick: (Mesa) -> Unit,
    private val onLongClick: (Mesa) -> Unit
) : ListAdapter<Mesa, MesaAdapter.VH>(Diff()) {

    inner class VH(val binding: ItemMesaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(mesa: Mesa) {
            binding.tvNumeroMesa.text = "Mesa ${mesa.numero}"
            binding.tvCapacidade.text = "${mesa.capacidade} lugares"
            binding.tvGarcom.text = mesa.garcom.ifEmpty { "" }
            binding.tvStatus.text = when (mesa.status) {
                StatusMesa.LIVRE -> "Livre"
                StatusMesa.OCUPADA -> "Ocupada"
                StatusMesa.CONTA_PEDIDA -> "Conta Pedida"
                StatusMesa.RESERVADA -> "Reservada"
            }
            val cor = when (mesa.status) {
                StatusMesa.LIVRE -> R.color.mesa_livre
                StatusMesa.OCUPADA -> R.color.mesa_ocupada
                StatusMesa.CONTA_PEDIDA -> R.color.mesa_conta
                StatusMesa.RESERVADA -> R.color.mesa_reservada
            }
            binding.cardMesa.setCardBackgroundColor(ContextCompat.getColor(binding.root.context, cor))
            binding.root.setOnClickListener { onClick(mesa) }
            binding.root.setOnLongClickListener { onLongClick(mesa); true }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemMesaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class Diff : DiffUtil.ItemCallback<Mesa>() {
        override fun areItemsTheSame(a: Mesa, b: Mesa) = a.id == b.id
        override fun areContentsTheSame(a: Mesa, b: Mesa) = a == b
    }
}
