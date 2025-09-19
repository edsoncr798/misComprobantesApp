package com.sales.miscomprobantes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class adaptadorItemComprobante extends RecyclerView.Adapter<adaptadorItemComprobante.viewHolderItemComprobante> {
    private List<itemComprobante> itemComprobantes;
    private Context context;

    public adaptadorItemComprobante(List<itemComprobante> itemComprobantes, Context context) {
        this.itemComprobantes = itemComprobantes;
        this.context = context;
    }

    @NonNull
    @Override
    public viewHolderItemComprobante onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_comprobante, parent, false);
        return new viewHolderItemComprobante(view);
    }

    @Override
    public void onBindViewHolder(@NonNull viewHolderItemComprobante holder, int position) {
        itemComprobante item = itemComprobantes.get(position);
        
        holder.txtCodigo.setText(item.getCodigo() != null ? item.getCodigo() : "");
        holder.txtDescripcion.setText(item.getDescripcion() != null ? item.getDescripcion() : "");
        holder.txtCantidad.setText(item.getCantidad() != null ? item.getCantidad().toString() : "0");
        holder.txtUnidad.setText(item.getUnidad() != null ? item.getUnidad() : "");
        holder.txtTotal.setText(item.getTotal() != null ? item.getTotal().toString() : "0.00");
    }

    @Override
    public int getItemCount() {
        return itemComprobantes != null ? itemComprobantes.size() : 0;
    }

    public class viewHolderItemComprobante extends RecyclerView.ViewHolder {
        private View view;
        private TextView txtCodigo, txtDescripcion, txtPrecio, txtCantidad, txtUnidad, txtTotal;
        public viewHolderItemComprobante(@NonNull View itemView) {
            super(itemView);
            view = itemView;
            txtCodigo = itemView.findViewById(R.id.item_txtCodigo);
            txtDescripcion = itemView.findViewById(R.id.item_txtDescripcion);
            txtCantidad = itemView.findViewById(R.id.item_txtCantidad);
            txtUnidad = itemView.findViewById(R.id.item_txtUnidad);
            txtTotal = itemView.findViewById(R.id.item_txtTotal);
        }
        public View getView() {
            return view;
        }

    }
}
