package com.aji_prayitno.fieldexception.provider;

public interface FieldNameProvider {
    
    /**
     * Menerjemahkan nama field internal Java menjadi nama properti JSON publik.
     * 
     * @param targetClass   Kelas DTO tempat field berada
     * @param javaFieldName Nama variabel asli di dalam kode Java
     * @return Nama field publik format JSON
     */
    String getField(Class<?> targetClass, String javaFieldName);
}
