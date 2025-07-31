package com.sales.miscomprobantes;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText txtComprobante;
    private TextView txtCliente, txtVendedor, txtFechaEmision, txtFechaVencimiento, txtDias, txtSaldo, txtTotal;
    private ImageButton btnBuscar;
    private AlertDialog alertDialog;
    private Gson gson = new Gson();
    private cabeceraComprobante miComprobante;
    private ArrayList<itemComprobante> itemsComprobante;
    private RecyclerView rvDetalle;
    private adaptadorItemComprobante adaItemComprobante = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtComprobante = findViewById(R.id.main_txtBusqueda);
        btnBuscar = findViewById(R.id.main_btnBuscar);
        txtCliente = findViewById(R.id.main_txtCliente);
        txtVendedor = findViewById(R.id.main_txtResponsable);
        txtFechaEmision = findViewById(R.id.main_txtFechaEmision);
        txtFechaVencimiento = findViewById(R.id.main_txtFechaVencimiento);
        txtDias = findViewById(R.id.main_txtDias);
        txtSaldo = findViewById(R.id.main_txtSaldo);
        txtTotal = findViewById(R.id.total);
        rvDetalle = findViewById(R.id.main_ReciclerItems);

        btnBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new buscar_cabeceraComprobante().execute();
                InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        });
    }

    class buscar_cabeceraComprobante extends AsyncTask {
        String respuestaWS, errorWS;

        @Override
        protected void onPreExecute() {
            mostrarProgressBar();
            //itemsComprobante = new ArrayList<>();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/miComprobante_obtenerCabecera";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "miComprobante_obtenerCabecera";
            String URL = "https://aplicaciones.comsanjuan.com/WsCsjInfo/servicios.asmx?WSDL";

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);
                respuesta.addProperty("numcp", txtComprobante.getText().toString());

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 50000);
                transporte.call(SOAP_ACTION, sobre);

                SoapPrimitive response = (SoapPrimitive) sobre.getResponse();
                respuestaWS = response.getValue().toString();

                String jsonResultado = sobre.getResponse().toString();
                miComprobante = new cabeceraComprobante();
                if (!jsonResultado.equals("null")) {
                    /*Type type = new TypeToken<List<cabeceraComprobante>>() {
                    }.getType();*/
                miComprobante = gson.fromJson(jsonResultado, cabeceraComprobante.class);
                }
                else {
                    errorWS = "No se encontró el documento.";
                    cancel(true);
                }
            } catch (SocketTimeoutException exc) {
                errorWS = "Tiempo de espera agotado. Revise su conexión a internet.";
                cancel(true);
            } catch (IOException exc) {
                errorWS = "Ocurrio un error al momento de capturar los datos. Intentelo nuevamente.";
                cancel(true);
            } catch (Exception ex) {
                errorWS = ex.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            //alertDialog.dismiss();
            txtCliente.setText(miComprobante.getNombreCliente());
            txtVendedor.setText(miComprobante.getNombreResponsable());;
            txtFechaEmision.setText(miComprobante.getFecha());
            txtFechaVencimiento.setText(miComprobante.getFechaVencimiento());
            txtDias.setText(miComprobante.getDias().toString());
            txtSaldo.setText(miComprobante.getSaldo().toString());
            txtTotal.setText(miComprobante.getTotal().toString());

            new buscar_detalleComprobante().execute();
        }

        @Override
        protected void onCancelled() {
            alertDialog.dismiss();
            mostrarAlerta(errorWS, "Aviso");
        }
    }

    class buscar_detalleComprobante extends AsyncTask {
        String respuestaWS, errorWS;

        @Override
        protected void onPreExecute() {
            //mostrarProgressBar();
            itemsComprobante = new ArrayList<>();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/miComprobante_obtenerDetalle";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "miComprobante_obtenerDetalle";
            String URL = "https://aplicaciones.comsanjuan.com/WsCsjInfo/servicios.asmx?WSDL";

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);
                respuesta.addProperty("numcp", txtComprobante.getText().toString());

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 50000);
                transporte.call(SOAP_ACTION, sobre);

                SoapPrimitive response = (SoapPrimitive) sobre.getResponse();
                respuestaWS = response.getValue().toString();

                String jsonResultado = sobre.getResponse().toString();
                if (!jsonResultado.equals("null")) {
                    Type type = new TypeToken<List<itemComprobante>>() {
                    }.getType();
                    itemsComprobante = gson.fromJson(jsonResultado, type);
                }
                else {
                    errorWS = "No se encontró el documento.";
                    cancel(true);
                }
            } catch (SocketTimeoutException exc) {
                errorWS = "Tiempo de espera agotado. Revise su conexión a internet.";
                cancel(true);
            } catch (IOException exc) {
                errorWS = "Ocurrio un error al momento de capturar los datos. Intentelo nuevamente.";
                cancel(true);
            } catch (Exception ex) {
                errorWS = ex.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            alertDialog.dismiss();
            rvDetalle.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
            adaItemComprobante = new adaptadorItemComprobante(itemsComprobante, getApplicationContext());
            rvDetalle.setAdapter(adaItemComprobante);
            adaItemComprobante.notifyDataSetChanged();
        }

        @Override
        protected void onCancelled() {
            alertDialog.dismiss();
            mostrarAlerta(errorWS, "Aviso");
        }
    }

    private void mostrarAlerta(String mensaje, String tipo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(tipo);
        builder.setMessage(mensaje);
        builder.setPositiveButton("Aceptar", null);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }

    private void mostrarProgressBar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View progress = getLayoutInflater().inflate(R.layout.progressbar, null);
        builder.setView(progress);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }
}