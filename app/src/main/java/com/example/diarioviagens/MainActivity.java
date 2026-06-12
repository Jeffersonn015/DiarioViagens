package com.example.diarioviagens;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diarioviagens.api.RetrofitClient;
import com.example.diarioviagens.api.WeatherApi;
import com.example.diarioviagens.api.WeatherResponse;
import com.example.diarioviagens.model.Visita;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import retrofit2.Callback;
import retrofit2.Response;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import retrofit2.Call;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private FusedLocationProviderClient fusedLocationClient;
    private TextView txtLatitude;
    private TextView txtLongitude;
    private TextView txtTemperatura;
    private TextView txtClima;
    private Button btnLocalizacao;
    private EditText edtTitulo;
    private EditText edtDescricao;
    private EditText edtData;
    private Spinner spCategoria;
    private CheckBox checkMemoravel;
    private CheckBox checkFavorito;
    private Button btnSalvar;
    private FirebaseFirestore db;
    private double latitudeAtual;
    private double longitudeAtual;
    private double temperaturaAtual;
    private String climaAtual;
    private double latitudeEdicao;
    private double longitudeEdicao;
    private double temperaturaEdicao;
    private String climaEdicao;
    private RecyclerView recyclerVisitas;
    private Button btnMostrarVisitas;
    private ArrayList<Visita> listaVisitas;
    private VisitaAdapter adapter;
    private String idVisitaEditando = null;
    private Button btnAtualizar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtLatitude = findViewById(R.id.txtLatitude);
        txtLongitude = findViewById(R.id.txtLongitude);
        txtTemperatura = findViewById(R.id.txtTemperatura);
        txtClima = findViewById(R.id.txtClima);

        btnLocalizacao = findViewById(R.id.btnLocalizacao);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnLocalizacao.setOnClickListener(v -> {
            obterLocalizacao(); //usuario clica o app procurar onde está ele no gps
        });

        edtTitulo = findViewById(R.id.edtTitulo);
        edtDescricao = findViewById(R.id.edtDescricao);
        edtData = findViewById(R.id.edtData);

        spCategoria = findViewById(R.id.spCategoria);
        checkMemoravel = findViewById(R.id.checkMemoravel);
        checkFavorito = findViewById(R.id.checkFavorito);

        btnSalvar = findViewById(R.id.btnSalvar); //quando ele clicar salva os campos preenchido no fire base

        btnAtualizar = findViewById(R.id.btnAtualizar); //clicou no botão salva as atualizações

        btnAtualizar.setOnClickListener(v -> {
            atualizarVisita();
        });

        btnMostrarVisitas = findViewById(R.id.btnMostrarVisitas);

        recyclerVisitas = findViewById(R.id.recyclerVisitas);

        listaVisitas = new ArrayList<>(); //lista para guardar as visitas

        adapter = new VisitaAdapter( //pega os dados e mostra na tela
                listaVisitas,

                //um cliqyue para editar a visita
                visita -> {
                    idVisitaEditando = visita.getId();

                    edtTitulo.setText(visita.getTitulo());
                    edtDescricao.setText(visita.getDescricao());
                    edtData.setText(visita.getData());

                    latitudeEdicao = visita.getLatitude();
                    longitudeEdicao = visita.getLongitude();
                    temperaturaEdicao = visita.getTemperatura();
                    climaEdicao = visita.getClima();

                    checkFavorito.setChecked(visita.isFavorito());
                    checkMemoravel.setChecked(visita.isMemoravel());
                },

                visita -> { //quando ele clicar para apagar o banco procura a visita e apaga
                    db.collection("visitas")
                            .document(visita.getId()) //busca pelo id
                            .delete() //delete
                            .addOnSuccessListener(aVoid -> {
                                carregarVisitas();
                                Toast.makeText(this, "Visita foi de arrasta", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Não deu para ir de base essa visita", Toast.LENGTH_SHORT).show();
                            });
                }
        );

        recyclerVisitas.setLayoutManager( //organizando
                new LinearLayoutManager(this));
        recyclerVisitas.setAdapter(adapter);

        // quando clicar no botão carrega todas as visitas salva no bd
        btnMostrarVisitas.setOnClickListener(v -> {
            carregarVisitas();
        });

        //categorias do spinner
        String[] categorias = {"Shoopingue", "Praiou", "Balada", "Restauranter"};


        // cria o adapter das categorias
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);

        // define o jeito quando a lista do Spinner abrir
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // coloca as categorias dentro do Spinner
        spCategoria.setAdapter(adapter);

        // quando clicar em salvar vai chamar o metodo salvar
        btnSalvar.setOnClickListener(v -> {salvarVisita();});

        db = FirebaseFirestore.getInstance();
    }

    private void obterLocalizacao() {
        //verifica se o app pode pegar a loc
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)

                //caso não tenha ele pede
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        //pega a ultima loc do cel
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> { // achou a loc
                    if(location != null){ // verifica se realmente encontrou
                        latitudeAtual = location.getLatitude(); // guarda a lati
                        longitudeAtual = location.getLongitude(); // guarda a longi

                        txtLatitude.setText("Latitude: " + latitudeAtual); // mostra natela
                        txtLongitude.setText("Longitude: " + longitudeAtual);

                        consultarClima(latitudeAtual, longitudeAtual); // enviar para pegar o clima naquela loc
                    }
                });

    }

    private String traduzirClima(int codigo){

        switch (codigo){

            case 0:
                return "O Céu está mais limpo que seu pé";

            case 1:
                return "Grande parte ta limpo";

            case 2:
                return "Ta maio meno nublado";

            case 3:
                return "Nubradoo, escuro";

            case 61:
                return "Chuva fraca";

            case 63:
                return "Chuva mais o menos forte";

            case 65:
                return "Chuva forte só";

            case 95:
                return "Tempestadeeeeeeee sai da rua";

            default:
                return "Não achei o crima";
        }
    }

    private void consultarClima(double latitude, double longitude) { // aqui busca o clima pela lat e long

        WeatherApi api = RetrofitClient.getRetrofit().create(WeatherApi.class); // cria uma conexão com api usando retrofit

        Call<WeatherResponse> call = api.getWeather( //monta a reeuisição usando os itens do gps
                        latitude,
                        longitude,
                        "temperature_2m,weather_code"
                );

        call.enqueue(new Callback<WeatherResponse>() { // envia a req para a api

            @Override //caso de bom
            public void onResponse(Call<WeatherResponse> call,
                                   Response<WeatherResponse> response) {

                if(response.isSuccessful() && response.body() != null){ //verifica se a resposta veio ok

                    WeatherResponse dados = response.body(); //guarda as resposta vindo da api

                    temperaturaAtual = dados.current.temperature_2m; // guarda a termp
                    climaAtual = traduzirClima(dados.current.weather_code); // aqui executa o metodo de traduzir o clima

                    txtTemperatura.setText(
                            "Temperatura: " + dados.current.temperature_2m + "°C"
                    );

                    txtClima.setText("Clima: " + climaAtual);
                }
            }

            @Override //caso de ruim
            public void onFailure(Call<WeatherResponse> call, Throwable t) {

                txtClima.setText("Erro ao tentar pegar o crimaa");

            }
        });
    }

    private void salvarVisita() {

        //pega oq foi digitado na tela
        String titulo = edtTitulo.getText().toString();
        String descricao = edtDescricao.getText().toString();
        String data = edtData.getText().toString();
        String categoria = spCategoria.getSelectedItem().toString();

        boolean memoravel = checkMemoravel.isChecked();
        boolean favorito = checkFavorito.isChecked();

        //verifica se tem campo vazio
        if(titulo.isEmpty() || descricao.isEmpty() || data.isEmpty()){
            Toast.makeText(
                    this,
                    "Preencha todos os campos né bb, ai complica",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Visita visita = new Visita( // cria o obj
                titulo,
                descricao,
                data,
                categoria,
                memoravel,
                favorito,
                latitudeAtual,
                longitudeAtual,
                temperaturaAtual,
                climaAtual
        );

        db.collection("visitas") //acessa o db visitas
                .add(visita)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(
                            MainActivity.this, "Visita salva pae, veri gude", Toast.LENGTH_SHORT
                    ).show();
                    limparCampos();

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(
                            MainActivity.this, "Erro ao salvar a visita parceiroo", Toast.LENGTH_SHORT
                    ).show();

                });

        Toast.makeText(
                this, "Visita cadastradaaaaaaaaaaa", Toast.LENGTH_SHORT
        ).show();

    }

    private void carregarVisitas() {

        db.collection("visitas") //acessa ao db
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    listaVisitas.clear(); //limpa a lista para não ficar repetindo

                    for (DocumentSnapshot doc : queryDocumentSnapshots) { //percorre os itens

                        Visita visita = doc.toObject(Visita.class); //transforma o doc do bd para obejt

                        if(visita != null){
                            visita.setId(doc.getId());
                            listaVisitas.add(visita);
                        }
                    }
                    adapter.notifyDataSetChanged(); //atualizar o recycler com as novas info
                })
                .addOnFailureListener(e -> { //deu erro
                    Toast.makeText(
                            this,
                            "Deu ruim ao puxar as visitas",
                            Toast.LENGTH_SHORT
                    ).show();

                });
    }

    private void atualizarVisita() {

        if(idVisitaEditando == null){
            Toast.makeText(
                    this, "Escolha a visita que você vai querer editar ", Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Visita visita = new Visita( //cria um novo obj com oq foi atualizado
                edtTitulo.getText().toString(),
                edtDescricao.getText().toString(),
                edtData.getText().toString(),
                spCategoria.getSelectedItem().toString(),
                checkMemoravel.isChecked(),
                checkFavorito.isChecked(),
                latitudeEdicao, //mantem a mesma
                longitudeEdicao,
                temperaturaEdicao,
                climaEdicao
        );

        db.collection("visitas")
                .document(idVisitaEditando) //procura pelo id
                .set(visita) //substitui pelos novos
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this, "Visita atualizada Paeeee", Toast.LENGTH_SHORT
                    ).show();

                    carregarVisitas();
                    limparCampos();

                    idVisitaEditando = null;
                });
    }

    private void limparCampos() {

        edtTitulo.setText("");
        edtDescricao.setText("");
        edtData.setText("");

        spCategoria.setSelection(0);

        checkMemoravel.setChecked(false);
        checkFavorito.setChecked(false);

        txtLatitude.setText("Latitude");
        txtLongitude.setText("Longitude");
        txtTemperatura.setText("Temperatura");
        txtClima.setText("Clima");

        idVisitaEditando = null;
    }

}