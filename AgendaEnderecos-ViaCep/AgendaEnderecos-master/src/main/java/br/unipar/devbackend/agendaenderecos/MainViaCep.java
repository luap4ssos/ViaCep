package br.unipar.devbackend.agendaenderecos;

import br.unipar.devbackend.agendaenderecos.model.Endereco;
import br.unipar.devbackend.agendaenderecos.service.ViaCepService;
import jakarta.xml.bind.JAXBException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainViaCep {

    public static void main(String[] args) throws IOException, JAXBException {
        String cep = "85900120"; //cep que estou buscando

        //nosso serviço de busca de cep
        ViaCepService viaCep = new ViaCepService();
        Endereco endereco = viaCep.buscarCep(cep);

        System.out.println("CEP: " + endereco.getCep() +
                ", Logradouro: " + endereco.getLogradouro() +
                ", Bairro: " + endereco.getBairro() +
                ", Localidade: " + endereco.getLocalidade() +
                "/" + endereco.getUf());

        //buscar um cep qualquer
        //verificar se esse cep existe no banco de dados
            //se existir, pede pra adicionar um cliente pra ele
            //se não existir, grava o novo cep com data e hora da gravação

        private EnderecoDAO enderecoDAO = new EnderecoDAO();

        public void cadastrarClientePorCep(String cep, String nomeCliente) {
            try {
                Endereco endereco = enderecoDAO.buscarPorCep(cep);

                if (endereco == null) {
                    System.out.println("CEP não encontrado no banco, consultando API ViaCEP...");
                    endereco = ViaCepService.buscarEnderecoNaApi(cep);

                    Session session = HibernateUtil.getSessionFactory().openSession();
                    Transaction tx = session.beginTransaction();
                    session.save(endereco);
                    tx.commit();
                    session.close();

                    System.out.println("Novo endereço cadastrado!");
                } else {
                    System.out.println("CEP já existente no banco.");
                }

                Cliente cliente = new Cliente();
                cliente.setNome(nomeCliente);
                cliente.setEndereco(endereco);

                Session session = HibernateUtil.getSessionFactory().openSession();
                Transaction tx = session.beginTransaction();
                session.save(cliente);
                tx.commit();
                session.close();

                System.out.println("Cliente cadastrado com sucesso!");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }
}
