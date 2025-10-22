package br.unipar.devbackend.agendaenderecos.service;

import br.unipar.devbackend.agendaenderecos.model.Endereco;
import jakarta.xml.bind.JAXBException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ViaCepService {

    public static Endereco buscarEnderecoNaApi(String cep) throws Exception {
        String url = "https://viacep.com.br/ws/" + cep + "/json/";

        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        br.close();

        JSONObject json = new JSONObject(sb.toString());

        Endereco endereco = new Endereco();
        endereco.setCep(json.getString("cep"));
        endereco.setLogradouro(json.optString("logradouro", ""));
        endereco.setBairro(json.optString("bairro", ""));
        endereco.setCidade(json.getString("localidade"));
        endereco.setEstado(json.getString("uf"));
        endereco.setDataCadastro(LocalDateTime.now());

        return endereco;
    }
}
