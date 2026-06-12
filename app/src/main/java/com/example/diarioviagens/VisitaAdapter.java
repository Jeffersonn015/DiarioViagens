package com.example.diarioviagens;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diarioviagens.model.Visita;

import java.util.ArrayList;

public class VisitaAdapter extends RecyclerView.Adapter<VisitaAdapter.MyViewHolder> { //renposavel por mostrar a visita no recicle

    public interface OnVisitaLongClick{ //clique longe
        void onLongClick(Visita visita);
    }
    public interface OnVisitaClick{ //clique rapido
        void onClick(Visita visita);
    }

    private ArrayList<Visita> lista;
    private OnVisitaLongClick listener;
    private OnVisitaClick clickListener;
    private OnVisitaLongClick longListener;
    public VisitaAdapter(
            ArrayList<Visita> lista,
            OnVisitaClick clickListener,
            OnVisitaLongClick longListener) {

        this.lista = lista;
        this.clickListener = clickListener;
        this.longListener = longListener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext()) //cria o layout
                .inflate(android.R.layout.simple_list_item_1,
                        parent,
                        false);

        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MyViewHolder holder,
            int position) {

        Visita visita = lista.get(position);

        holder.textView.setText( //mostra a tela

                "\nTítulo: " + visita.getTitulo()
                        + "\nDescrição: " + visita.getDescricao()
                        + "\nData: " + visita.getData()
                        + "\nCategoria: " + visita.getCategoria()
                        + "\nLatitude: " + visita.getLatitude()
                        + "\nLongitude: " + visita.getLongitude()
                        + "\nTemperatura: " + visita.getTemperatura()
                        + "\nClima: " + visita.getClima()
                        + "\nFavorito: " + (visita.isFavorito() ? "Sim" : "Não")
                        + "\nMemorável: " + (visita.isMemoravel() ? "Sim" : "Não")
                        + "\n______________________________________________"
        );

        holder.itemView.setOnClickListener(v -> { //quando clico curto abre para editae
            clickListener.onClick(visita);
        });

        holder.itemView.setOnLongClickListener(v -> { //quando fico segurando deleta
            longListener.onLongClick(visita);
            return true;
        });
    }
    @Override
    public int getItemCount() {
        return lista.size();
    }
    static class MyViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(android.R.id.text1);
        }
    }
}