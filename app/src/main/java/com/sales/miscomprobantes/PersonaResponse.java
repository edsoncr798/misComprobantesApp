package com.sales.miscomprobantes;

public class PersonaResponse {
    private boolean success;
    private boolean isPersona;
    private String message;
    private PersonaData data;

    public PersonaResponse() {}

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean isPersona() {
        return isPersona;
    }

    public void setPersona(boolean persona) {
        isPersona = persona;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public PersonaData getData() {
        return data;
    }

    public void setData(PersonaData data) {
        this.data = data;
    }

    public static class PersonaData {
        private int IdPersona;
        private String Codigo;
        private String Nombre;
        private String ApellidoPaterno;
        private String ApellidoMaterno;
        private String DocIdentidad;
        
        // Nuevos campos del stored procedure
        private String NumeroTelefono;
        private int IdCanal;
        private String Canal;
        private int IdGrupoVentas;
        private String GrupoVentas;

        public PersonaData() {}

        public int getIdPersona() {
            return IdPersona;
        }

        public void setIdPersona(int idPersona) {
            IdPersona = idPersona;
        }

        public String getCodigo() {
            return Codigo;
        }

        public void setCodigo(String codigo) {
            Codigo = codigo;
        }

        public String getNombre() {
            return Nombre;
        }

        public void setNombre(String nombre) {
            Nombre = nombre;
        }

        public String getDocIdentidad() {
            return DocIdentidad;
        }

        public void setDocIdentidad(String docIdentidad) {
            DocIdentidad = docIdentidad;
        }
        
        public String getNumeroTelefono() {
            return NumeroTelefono;
        }
        
        public void setNumeroTelefono(String numeroTelefono) {
            NumeroTelefono = numeroTelefono;
        }
        
        public int getIdCanal() {
            return IdCanal;
        }
        
        public void setIdCanal(int idCanal) {
            IdCanal = idCanal;
        }
        
        public String getCanal() {
            return Canal;
        }
        
        public void setCanal(String canal) {
            Canal = canal;
        }
        
        public int getIdGrupoVentas() {
            return IdGrupoVentas;
        }
        
        public void setIdGrupoVentas(int idGrupoVentas) {
            IdGrupoVentas = idGrupoVentas;
        }
        
        public String getGrupoVentas() {
            return GrupoVentas;
        }
        
        public void setGrupoVentas(String grupoVentas) {
            GrupoVentas = grupoVentas;
        }
    }
}