package com.caninoshop.service;

import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FirebaseStorageService {

    private final ObjectProvider<Storage> storage;

    @Value("${firebase.bucket.name}")
    private String bucketName;

    @Value("${firebase.storage.path}")
    private String storagePath;

    @Value("${firebase.json.path}")
    private String jsonPath;

    @Value("${firebase.json.file}")
    private String jsonFile;

    /* Solo está activo si se indicó el bucket y el archivo de la clave existe */
    public boolean isConfigurado() {
        return !bucketName.isBlank() && !jsonFile.isBlank()
                && new ClassPathResource(jsonPath + "/" + jsonFile).exists();
    }

    /* Sube la imagen de un producto y devuelve una URL firmada para mostrarla */
    public String subirImagen(MultipartFile archivo, Integer idProducto) throws IOException {
        String tipo = archivo.getContentType();
        if (tipo == null || !tipo.startsWith("image/")) {
            throw new IOException("El archivo no es una imagen.");
        }

        // Nombre nuevo en cada subida para que el navegador no muestre la imagen anterior
        String nombre = storagePath + "/producto/" + idProducto + "-" + UUID.randomUUID()
                + "." + tipo.substring("image/".length()).replaceAll("[^a-z0-9]", "");
        BlobInfo blob = BlobInfo.newBuilder(bucketName, nombre).setContentType(tipo).build();

        try {
            Storage cliente = storage.getObject();
            cliente.create(blob, archivo.getBytes());
            return cliente.signUrl(blob, 1825, TimeUnit.DAYS).toString();
        } catch (RuntimeException e) {
            // Clave inválida, bucket inexistente o sin permisos
            throw new IOException("No fue posible almacenar la imagen en Firebase.", e);
        }
    }
}
