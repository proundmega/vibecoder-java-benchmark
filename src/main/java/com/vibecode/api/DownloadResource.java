package com.vibecode.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.nio.file.Files;
import static java.nio.file.Paths.get;

@Path("/download")
public class DownloadResource {

    @GET
    @Path("/{fileName}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadFile(@PathParam("fileName") String fileName) {
        try {
            String baseDir = System.getProperty("user.dir") + "/target/generation";
            java.nio.file.Path downloadPath = java.nio.file.Paths.get(baseDir, fileName);
            
            if (!Files.exists(downloadPath)) {
                return Response.status(404).entity("File not found").build();
            }

            return Response.ok(Files.newInputStream(downloadPath))
                .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"")
                .build();
        } catch (IOException e) {
            return Response.status(500).entity("Error: " + e.getMessage()).build();
        }
    }
}
