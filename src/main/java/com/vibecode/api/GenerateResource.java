package com.vibecode.api;

import com.vibecode.ClassGenerator;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.Map;

@Path("/generate")
public class GenerateResource {

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response generate(@QueryParam("count") String count,
                           @QueryParam("lines") String lines,
                           @QueryParam("outputDir") String outputDir) {
        try {
            int cnt = Integer.parseInt(count != null ? count : "100");
            int lng = Integer.parseInt(lines != null ? lines : "80");
            String dir = outputDir != null ? outputDir : "target/generation/test";

            ClassGenerator.generate(cnt, lng, dir);

            StringBuilder response = new StringBuilder();
            response.append("{\"status\":\"success\",").append("\"generated\":").append(cnt).append(",\"linesPerClass\":").append(lng).append(",\"outputDir\":\"").append(dir).append("\",\"message\":\"Classes generated successfully\"}");
            
            return Response.ok(response.toString(), MediaType.APPLICATION_JSON).build();
        } catch (Exception e) {
            StringBuilder error = new StringBuilder();
            error.append("{\"status\":\"error\",\"message\":\"").append(e.getMessage() != null ? e.getMessage() : "").append("\"}");
            return Response.ok(error.toString(), MediaType.APPLICATION_JSON).build();
        }
    }

    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response generateFromJson(GenRequest request) {
        try {
            int cnt = request.count != null ? request.count : 100;
            int lng = request.lines != null ? request.lines : 80;
            String dir = request.outputDir != null ? request.outputDir : "target/generation/test";

            ClassGenerator.generate(cnt, lng, dir);

            StringBuilder response = new StringBuilder();
            response.append("{\"status\":\"success\",").append("\"generated\":").append(cnt).append(",\"linesPerClass\":").append(lng).append(",\"outputDir\":\"").append(dir).append("\",\"message\":\"Classes generated successfully\"}");
            
            return Response.ok(response.toString(), MediaType.APPLICATION_JSON).build();
        } catch (Exception e) {
            StringBuilder error = new StringBuilder();
            error.append("{\"status\":\"error\",\"message\":\"").append(e.getMessage() != null ? e.getMessage() : "").append("\"}");
            return Response.ok(error.toString(), MediaType.APPLICATION_JSON).build();
        }
    }

    static class GenRequest {
        public Integer count = 100;
        public Integer lines = 80;
        public String outputDir = "target/generation/test";
    }
}
