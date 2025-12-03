package org.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.DAO.DAO;
import org.model.Produto;

public class Controller {

    @FXML private TextField tfNome;
    @FXML private TextField tfPreco;
    @FXML private TextField tfQuantidade;

    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, Long> colunaId;
    @FXML private TableColumn<Produto, String> colunaNome;
    @FXML private TableColumn<Produto, Double> colunaPreco;
    @FXML private TableColumn<Produto, Integer> colunaQuantidade;

    private ObservableList<Produto> lista;
    private DAO dao = new DAO();

    @FXML
    public void initialize() {
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaPreco.setCellValueFactory(new PropertyValueFactory<>("preco"));
        colunaQuantidade.setCellValueFactory(new PropertyValueFactory<>("quantidade"));

        // Formata o preço com duas casas decimais
        colunaPreco.setCellFactory(tc -> new TableCell<Produto, Double>() {
            @Override
            protected void updateItem(Double preco, boolean empty) {
                super.updateItem(preco, empty);
                setText(empty ? null : String.format("R$ %.2f", preco));
            }
        });

        lista = FXCollections.observableArrayList(dao.listarTodos());
        tabelaProdutos.setItems(lista);

        tabelaProdutos.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            if (novo != null) {
                preencherCampos(novo);
            }
        });
    }

    private void preencherCampos(Produto p) {
        tfNome.setText(p.getNome());
        tfPreco.setText(String.valueOf(p.getPreco()));
        tfQuantidade.setText(String.valueOf(p.getQuantidade()));
    }

    @FXML
    public void onAdicionar() {
        try {
            if (!validarCampos()) return;

            Produto novo = new Produto(
                    tfNome.getText(),
                    Double.valueOf(tfPreco.getText()),
                    Integer.valueOf(tfQuantidade.getText())
            );

            dao.salvar(novo);
            lista.add(novo);
            limpar();

        } catch (Exception e) {
            erro("Erro ao adicionar: " + e.getMessage());
        }
    }

    @FXML
    public void onAtualizar() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            erro("Selecione um produto!");
            return;
        }

        try {
            if (!validarCampos()) return;

            selecionado.setNome(tfNome.getText());
            selecionado.setPreco(Double.valueOf(tfPreco.getText()));
            selecionado.setQuantidade(Integer.valueOf(tfQuantidade.getText()));

            dao.atualizar(selecionado);
            tabelaProdutos.refresh();
            limpar();  // Limpa os campos após atualizar

        } catch (Exception e) {
            erro("Erro ao atualizar: " + e.getMessage());
        }
    }

    @FXML
    public void onExcluir() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            erro("Selecione um produto!");
            return;
        }

        try {
            dao.excluir(selecionado);
            lista.remove(selecionado);
            limpar();  // Limpa os campos após excluir

        } catch (Exception e) {
            erro("Erro ao excluir: " + e.getMessage());
        }
    }

    private void limpar() {
        tfNome.clear();
        tfPreco.clear();
        tfQuantidade.clear();
        tabelaProdutos.getSelectionModel().clearSelection();
    }

    private void erro(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.show();
    }

    private boolean validarCampos() {
        if (tfNome.getText().isEmpty() || tfPreco.getText().isEmpty() || tfQuantidade.getText().isEmpty()) {
            erro("Preencha todos os campos!");
            return false;
        }
        try {
            Double.parseDouble(tfPreco.getText());
            Integer.parseInt(tfQuantidade.getText());
        } catch (NumberFormatException e) {
            erro("Preço ou quantidade inválidos!");
            return false;
        }
        return true;
    }
}
