package br.unipar.devbackend.agendaenderecos;

import br.unipar.devbackend.agendaenderecos.dao.EnderecoDAO;
import br.unipar.devbackend.agendaenderecos.model.Cliente;
import br.unipar.devbackend.agendaenderecos.model.Endereco;
import br.unipar.devbackend.agendaenderecos.utils.EntityManagerUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        EntityManagerUtil.getEmf();
        EntityManager em = EntityManagerUtil.getEm();
        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Informe o CEP do cliente: ");
            String cep = sc.nextLine().trim();

            EnderecoDAO enderecoDAO = new EnderecoDAO(em);
            List<Endereco> enderecos = enderecoDAO.findByCep(cep);

            Endereco endereco;
            if (!enderecos.isEmpty()) {
                endereco = enderecos.get(0);
                System.out.println("CEP encontrado no banco: " + endereco.getLogradouro() + ", " + endereco.getBairro());
            } else {
                // Buscar via API
                endereco = ViaCepService.buscarEndereco(cep);
                if (endereco != null) {
                    em.getTransaction().begin();
                    em.persist(endereco);
                    em.getTransaction().commit();
                    System.out.println("CEP não encontrado no banco. Endereço criado via API ViaCEP.");
                } else {
                    System.out.println("CEP inválido ou não encontrado na API.");
                    return;
                }
            }

            // Cadastro do cliente
            System.out.print("Informe o nome do cliente: ");
            String nome = sc.nextLine().trim();

            System.out.print("Informe o email do cliente: ");
            String email = sc.nextLine().trim();

            Cliente cliente = new Cliente();
            cliente.setNome(nome);
            cliente.setEmail(email);
            cliente.setEndereco(endereco);

            em.getTransaction().begin();
            em.persist(cliente);
            em.getTransaction().commit();

            System.out.println("Cliente cadastrado com sucesso!");
            System.out.println("Cliente: " + cliente.getNome() + " - Endereço: " + endereco.getLogradouro() + ", " + endereco.getBairro());

        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            if (em.isOpen()) em.close();
            EntityManagerUtil.closeEmf();
            sc.close();
        }
    }
}
