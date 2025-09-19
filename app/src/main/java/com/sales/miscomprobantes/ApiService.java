package com.sales.miscomprobantes;

import android.os.AsyncTask;
import android.os.Build;
import android.util.Log;

import androidx.annotation.RequiresApi;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import java.io.IOException;
import java.security.cert.CertificateException;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class ApiService {
    private static final String TAG = "ApiService";

    public interface ApiCallback<T> {
        void onSuccess(T response);
        void onError(String error);
    }

    public static void validateDocument(String dni, ApiCallback<ApiResponse> callback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
            new ValidateDocumentTask(callback).execute(dni);
        }
    }
    
    public static void validatePersona(String dni, String codUser, ApiCallback<PersonaResponse> callback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
            new ValidatePersonaTask(callback).execute(dni, codUser);
        }
    }
    
    public static void enviarReciboDigital(ReciboDigital reciboDigital, ApiCallback<ReciboDigitalResponse> callback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
            new EnviarReciboDigitalTask(callback).execute(reciboDigital);
        }
    }
    
    public static void obtenerRecibosPorUsuario(int idVendedor, String fechaInicio, String fechaFin, ApiCallback<RecibosListResponse> callback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
            new ObtenerRecibosTask(callback).execute(idVendedor, fechaInicio, fechaFin);
        }
    }
    
    public static void buscarComprobante(String numero, int tipo, ApiCallback<List<ComprobanteResponse>> callback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
            new BuscarComprobanteTask(callback).execute(numero, String.valueOf(tipo));
        }
    }
    
    public static void obtenerProximoCorrelativo(ApiCallback<CorrelativoResponse> callback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
            new ObtenerCorrelativoTask(callback).execute();
        }
    }
    
    public static void buscarDetalleComprobante(String numeroComprobante, ApiCallback<List<itemComprobante>> callback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
            new BuscarDetalleComprobanteTask(callback).execute(numeroComprobante);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.CUPCAKE)
    private static class ValidateDocumentTask extends AsyncTask<String, Void, ApiResponse> {
        private ApiCallback<ApiResponse> callback;
        private String errorMessage;

        public ValidateDocumentTask(ApiCallback<ApiResponse> callback) {
            this.callback = callback;
        }

        @Override
        protected ApiResponse doInBackground(String... params) {
            String dni = params[0];
            String url = "https://api.comsanjuan.com:8443/api/validate-doc/" + dni;

            try {
                // Crear un cliente HTTP que confíe en todos los certificados (solo para desarrollo)
                OkHttpClient client = getUnsafeOkHttpClient();

                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("Accept", "application/json")
                        .addHeader("Content-Type", "application/json")
                        .build();

                Log.d(TAG, "Realizando petición a: " + url);
                Response response = client.newCall(request).execute();
                
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    Log.d(TAG, "Respuesta recibida: " + jsonResponse);
                    
                    Gson gson = new Gson();
                    return gson.fromJson(jsonResponse, ApiResponse.class);
                } else {
                    errorMessage = "Error en la respuesta del servidor: " + response.code() + " - " + response.message();
                    Log.e(TAG, errorMessage);
                    return null;
                }

            } catch (IOException e) {
                // Verificar si es un error de payload demasiado grande
                if (e.getMessage() != null && (e.getMessage().contains("413") || 
                    e.getMessage().toLowerCase().contains("payload") || 
                    e.getMessage().toLowerCase().contains("too large"))) {
                    errorMessage = "El recibo es demasiado grande para el servidor. Intente reducir el tamaño de las firmas.";
                    Log.e(TAG, "PayloadTooLargeError detectado en IOException: " + e.getMessage());
                } else {
                    errorMessage = "Error de conexión: " + e.getMessage();
                    Log.e(TAG, errorMessage, e);
                }
                return null;
            } catch (Exception e) {
                errorMessage = "Error inesperado: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(ApiResponse result) {
            if (result != null && callback != null) {
                callback.onSuccess(result);
            } else if (callback != null) {
                callback.onError(errorMessage != null ? errorMessage : "Error desconocido");
            }
        }
    }
    
    @RequiresApi(api = Build.VERSION_CODES.CUPCAKE)
    private static class ValidatePersonaTask extends AsyncTask<String, Void, PersonaResponse> {
        private ApiCallback<PersonaResponse> callback;
        private String errorMessage;

        public ValidatePersonaTask(ApiCallback<PersonaResponse> callback) {
            this.callback = callback;
        }

        @Override
        protected PersonaResponse doInBackground(String... params) {
            String dni = params[0];
            String codUser = params[1];
            String url = "https://api.comsanjuan.com:8443/api/validate-persona/" + dni + "/" + codUser;

            try {
                OkHttpClient client = getUnsafeOkHttpClient();

                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("Accept", "application/json")
                        .addHeader("Content-Type", "application/json")
                        .build();

                Log.d(TAG, "Realizando petición a: " + url);
                Response response = client.newCall(request).execute();
                
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    Log.d(TAG, "Respuesta recibida: " + jsonResponse);
                    
                    Gson gson = new Gson();
                    return gson.fromJson(jsonResponse, PersonaResponse.class);
                } else {
                    errorMessage = "Error en la respuesta del servidor: " + response.code() + " - " + response.message();
                    Log.e(TAG, errorMessage);
                    return null;
                }

            } catch (IOException e) {
                errorMessage = "Error de conexión: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            } catch (Exception e) {
                errorMessage = "Error inesperado: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(PersonaResponse result) {
            if (result != null && callback != null) {
                callback.onSuccess(result);
            } else if (callback != null) {
                callback.onError(errorMessage != null ? errorMessage : "Error desconocido");
            }
        }
    }
    
    @RequiresApi(api = Build.VERSION_CODES.CUPCAKE)
    private static class EnviarReciboDigitalTask extends AsyncTask<Object, Void, ReciboDigitalResponse> {
        private ApiCallback<ReciboDigitalResponse> callback;
        private String errorMessage;

        public EnviarReciboDigitalTask(ApiCallback<ReciboDigitalResponse> callback) {
            this.callback = callback;
        }

        @Override
        protected ReciboDigitalResponse doInBackground(Object... params) {
            ReciboDigital reciboDigital = (ReciboDigital) params[0];
            String url = "https://api.comsanjuan.com:8443/api/recibo-digital";

            try {
                // Validar tamaño del payload antes de enviar
                if (!reciboDigital.validarTamanoPayload()) {
                    errorMessage = "El recibo es demasiado grande para enviar. Intente reducir el tamaño de las firmas.";
                    Log.e(TAG, "Payload demasiado grande, cancelando envío");
                    return null;
                }
                
                OkHttpClient client = getUnsafeOkHttpClient();
                
                // Convertir el objeto ReciboDigital a JSON
                Gson gson = new Gson();
                String jsonBody = reciboDigital.toJSON();
                
                int payloadSize = jsonBody.getBytes().length;
                Log.d(TAG, "Enviando recibo digital (" + payloadSize + " bytes): " + 
                    jsonBody.substring(0, Math.min(200, jsonBody.length())) + "...");
                
                // Crear el cuerpo de la petición
                MediaType JSON = MediaType.get("application/json; charset=utf-8");
                RequestBody body = RequestBody.create(jsonBody, JSON);

                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("Accept", "application/json")
                        .addHeader("Content-Type", "application/json")
                        .post(body)
                        .build();

                Log.d(TAG, "Realizando petición POST a: " + url);
                Response response = client.newCall(request).execute();
                
                // Manejo específico de PayloadTooLargeError (413)
                if (response.code() == 413) {
                    errorMessage = "El recibo es demasiado grande para el servidor. Código de error: 413 (PayloadTooLargeError)";
                    Log.e(TAG, "PayloadTooLargeError: " + response.message() + " - Tamaño del payload: " + payloadSize + " bytes");
                    return null;
                }
                
                if (response.body() != null) {
                    String jsonResponse = response.body().string();
                    Log.d(TAG, "Respuesta recibida: " + jsonResponse);
                    
                    ReciboDigitalResponse reciboResponse = gson.fromJson(jsonResponse, ReciboDigitalResponse.class);
                    reciboResponse.setHttpStatusCode(response.code());
                    
                    return reciboResponse;
                } else {
                    errorMessage = "Error en la respuesta del servidor: " + response.code() + " - " + response.message();
                    Log.e(TAG, errorMessage);
                    return null;
                }

            } catch (IOException e) {
                errorMessage = "Error de conexión: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            } catch (Exception e) {
                errorMessage = "Error inesperado: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(ReciboDigitalResponse result) {
            if (result != null && callback != null) {
                callback.onSuccess(result);
            } else if (callback != null) {
                callback.onError(errorMessage != null ? errorMessage : "Error desconocido");
            }
        }
    }
    
    @RequiresApi(api = Build.VERSION_CODES.CUPCAKE)
    private static class ObtenerRecibosTask extends AsyncTask<Object, Void, RecibosListResponse> {
        private ApiCallback<RecibosListResponse> callback;
        private String errorMessage;

        public ObtenerRecibosTask(ApiCallback<RecibosListResponse> callback) {
            this.callback = callback;
        }

        @Override
        protected RecibosListResponse doInBackground(Object... params) {
            int idVendedor = (Integer) params[0];
            String fechaInicio = (String) params[1];
            String fechaFin = (String) params[2];
            
            // Construir URL con query parameters según la documentación de la API
            StringBuilder urlBuilder = new StringBuilder("https://api.comsanjuan.com:8443/api/recibo-digital");
            
            // Agregar idVendedor como parámetro obligatorio
            urlBuilder.append("?idVendedor=").append(idVendedor);
            
            // Agregar parámetros opcionales de fecha
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                urlBuilder.append("&fechaInicio=").append(fechaInicio);
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                urlBuilder.append("&fechaFin=").append(fechaFin);
            }
            
            String url = urlBuilder.toString();

            try {
                OkHttpClient client = getUnsafeOkHttpClient();

                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("Accept", "application/json")
                        .addHeader("Content-Type", "application/json")
                        .build();

                Log.d(TAG, "Realizando petición GET a: " + url);
                Response response = client.newCall(request).execute();
                
                if (response.body() != null) {
                    String jsonResponse = response.body().string();
                    Log.d(TAG, "Respuesta recibida: " + jsonResponse);
                    
                    Gson gson = new Gson();
                    RecibosListResponse recibosResponse = gson.fromJson(jsonResponse, RecibosListResponse.class);
                    recibosResponse.setHttpStatusCode(response.code());
                    
                    return recibosResponse;
                } else {
                    errorMessage = "Error en la respuesta del servidor: " + response.code() + " - " + response.message();
                    Log.e(TAG, errorMessage);
                    return null;
                }

            } catch (IOException e) {
                errorMessage = "Error de conexión: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            } catch (Exception e) {
                errorMessage = "Error inesperado: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(RecibosListResponse result) {
            if (result != null && callback != null) {
                callback.onSuccess(result);
            } else if (callback != null) {
                callback.onError(errorMessage != null ? errorMessage : "Error desconocido");
            }
        }
    }
    
    @RequiresApi(api = Build.VERSION_CODES.CUPCAKE)
    private static class BuscarComprobanteTask extends AsyncTask<String, Void, List<ComprobanteResponse>> {
        private ApiCallback<List<ComprobanteResponse>> callback;
        private String errorMessage;

        public BuscarComprobanteTask(ApiCallback<List<ComprobanteResponse>> callback) {
            this.callback = callback;
        }

        @Override
        protected List<ComprobanteResponse> doInBackground(String... params) {
            String numero = params[0];
            String tipo = params[1];
            String url = "https://api.comsanjuan.com:8443/api/comprobante/cp/" + numero + "?tipo=" + tipo;

            try {
                OkHttpClient client = getUnsafeOkHttpClient();

                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("Accept", "application/json")
                        .addHeader("Content-Type", "application/json")
                        .build();

                Log.d(TAG, "Realizando petición a: " + url);
                Response response = client.newCall(request).execute();
                
                if (response.isSuccessful() && response.body() != null) {
                    String jsonResponse = response.body().string();
                    Log.d(TAG, "Respuesta recibida: " + jsonResponse);
                    
                    Gson gson = new Gson();
                    Type listType = new com.google.gson.reflect.TypeToken<List<ComprobanteResponse>>(){}.getType();
                    return gson.fromJson(jsonResponse, listType);
                } else {
                    errorMessage = "Error en la respuesta del servidor: " + response.code() + " - " + response.message();
                    Log.e(TAG, errorMessage);
                    return null;
                }

            } catch (IOException e) {
                errorMessage = "Error de conexión: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            } catch (Exception e) {
                errorMessage = "Error inesperado: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(List<ComprobanteResponse> result) {
            if (result != null && !result.isEmpty() && callback != null) {
                callback.onSuccess(result);
            } else if (callback != null) {
                callback.onError(errorMessage != null ? errorMessage : "No se encontraron comprobantes");
            }
        }
    }
    
    @RequiresApi(api = Build.VERSION_CODES.CUPCAKE)
    private static class ObtenerCorrelativoTask extends AsyncTask<Void, Void, CorrelativoResponse> {
        private ApiCallback<CorrelativoResponse> callback;
        private String errorMessage;

        public ObtenerCorrelativoTask(ApiCallback<CorrelativoResponse> callback) {
            this.callback = callback;
        }

        @Override
        protected CorrelativoResponse doInBackground(Void... params) {
            String url = "https://api.comsanjuan.com:8443/api/recibo-digital/proximo-correlativo";

            try {
                OkHttpClient client = getUnsafeOkHttpClient();

                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("Accept", "application/json")
                        .addHeader("Content-Type", "application/json")
                        .build();

                Log.d(TAG, "Obteniendo próximo número correlativo desde: " + url);
                Response response = client.newCall(request).execute();
                
                if (response.body() != null) {
                    String jsonResponse = response.body().string();
                    Log.d(TAG, "Respuesta correlativo recibida: " + jsonResponse);
                    
                    Gson gson = new Gson();
                    CorrelativoResponse correlativoResponse = gson.fromJson(jsonResponse, CorrelativoResponse.class);
                    correlativoResponse.setHttpStatusCode(response.code());
                    
                    return correlativoResponse;
                } else {
                    errorMessage = "Error en la respuesta del servidor: " + response.code() + " - " + response.message();
                    Log.e(TAG, errorMessage);
                    return null;
                }

            } catch (IOException e) {
                errorMessage = "Error de conexión al obtener correlativo: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            } catch (Exception e) {
                errorMessage = "Error inesperado al obtener correlativo: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(CorrelativoResponse result) {
            if (result != null && callback != null) {
                callback.onSuccess(result);
            } else if (callback != null) {
                callback.onError(errorMessage != null ? errorMessage : "Error desconocido al obtener correlativo");
            }
        }
    }
    
    @RequiresApi(api = Build.VERSION_CODES.CUPCAKE)
    private static class BuscarDetalleComprobanteTask extends AsyncTask<String, Void, List<itemComprobante>> {
        private ApiCallback<List<itemComprobante>> callback;
        private String errorMessage;

        public BuscarDetalleComprobanteTask(ApiCallback<List<itemComprobante>> callback) {
            this.callback = callback;
        }

        @Override
        protected List<itemComprobante> doInBackground(String... params) {
            String numeroComprobante = params[0];
            String url = "https://api.comsanjuan.com:8443/api/comprobante/cpDetail/" + numeroComprobante;

            try {
                OkHttpClient client = getUnsafeOkHttpClient();

                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("Accept", "application/json")
                        .addHeader("Content-Type", "application/json")
                        .build();

                Log.d(TAG, "Realizando petición de detalle a: " + url);
                Response response = client.newCall(request).execute();
                
                if (response.isSuccessful() && response.body() != null) {
                     String jsonResponse = response.body().string();
                     Log.d(TAG, "Respuesta de detalle recibida: " + jsonResponse);
                     
                     // Parsear JSON a lista de itemComprobante
                     if (jsonResponse != null && !jsonResponse.trim().isEmpty() && !jsonResponse.equals("null")) {
                         try {
                             Gson gson = new Gson();
                             Type listType = new TypeToken<List<itemComprobante>>(){}.getType();
                             List<itemComprobante> items = gson.fromJson(jsonResponse, listType);
                             
                             // Si no hay items, devolver lista vacía
                             if (items == null) {
                                 items = new ArrayList<>();
                                 Log.d(TAG, "Items parseados: null, devolviendo lista vacía");
                             } else {
                                 Log.d(TAG, "Número de items parseados: " + items.size());
                             }
                             
                             return items;
                         } catch (JsonSyntaxException e) {
                             Log.e(TAG, "Error de sintaxis JSON en detalle: " + e.getMessage());
                             return new ArrayList<>();
                         }
                     } else {
                         Log.d(TAG, "Respuesta vacía o null, devolviendo lista vacía");
                         return new ArrayList<>();
                     }
                 } else if (response.code() == 404) {
                     Log.d(TAG, "Endpoint de detalle no encontrado (404), devolviendo lista vacía");
                     return new ArrayList<>();
                 } else {
                     Log.e(TAG, "Error del servidor al obtener detalle. Código: " + response.code());
                     return new ArrayList<>();
                 }

            } catch (IOException e) {
                 errorMessage = "Error de conexión al obtener detalle: " + e.getMessage();
                 Log.e(TAG, errorMessage, e);
                 return new ArrayList<>();
             } catch (Exception e) {
                 errorMessage = "Error inesperado al obtener detalle: " + e.getMessage();
                 Log.e(TAG, errorMessage, e);
                 return new ArrayList<>();
             }
         }
 
         @Override
         protected void onPostExecute(List<itemComprobante> result) {
             if (callback != null) {
                 if (result != null) {
                     // Lista vacía es un resultado válido (comprobante sin detalle)
                     callback.onSuccess(result);
                 } else {
                     callback.onError(errorMessage != null ? errorMessage : "Error desconocido al obtener detalle");
                 }
             }
         }
    }

    // Método para crear un cliente HTTP que confíe en todos los certificados
    // NOTA: Solo usar en desarrollo, no en producción
    private static OkHttpClient getUnsafeOkHttpClient() {
        try {
            // Crear un trust manager que acepta todos los certificados
            final TrustManager[] trustAllCerts = new TrustManager[] {
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                    }

                    @Override
                    public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                    }

                    @Override
                    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                        return new java.security.cert.X509Certificate[]{};
                    }
                }
            };

            // Instalar el trust manager que acepta todos
            final SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

            // Crear un ssl socket factory con nuestro trust manager
            final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            OkHttpClient.Builder builder = new OkHttpClient.Builder();
            builder.sslSocketFactory(sslSocketFactory, (X509TrustManager)trustAllCerts[0]);
            builder.hostnameVerifier(new HostnameVerifier() {
                @Override
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            });
            builder.connectTimeout(30, TimeUnit.SECONDS);
            builder.readTimeout(30, TimeUnit.SECONDS);

            return builder.build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}