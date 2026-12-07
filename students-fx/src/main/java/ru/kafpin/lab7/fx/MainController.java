package ru.kafpin.lab7.fx;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import ru.kafpin.lab7.fx.model.Department;
import ru.kafpin.lab7.fx.model.Student;

import java.util.List;
import java.util.Optional;

public class MainController {
    private final StudentApiClient apiClient = new StudentApiClient();
    private final ObservableList<Student> studentsData = FXCollections.observableArrayList();

    private final TableView<Student> tableView = new TableView<>();
    private final TextField tfName = new TextField();
    private final TextField tfAge = new TextField();
    private final TextField tfGroup = new TextField();
    private final TextField tfDepartment = new TextField();
    private final TextField tfIdSearch = new TextField();
    private final TextField tfGroupFilter = new TextField();
    private final Label lblStatus = new Label("Готово");

    private Long selectedStudentId = null;

    public Parent createView() {
        setupTable();

        tfName.setPromptText("Имя студента");
        tfAge.setPromptText("Возраст");
        tfGroup.setPromptText("Группа (напр. ПИН-123)");
        tfDepartment.setPromptText("Отделение/направление");

        Button btnAdd = new Button("Добавить");
        Button btnUpdate = new Button("Изменить выбранного");
        Button btnDelete = new Button("Удалить");
        Button btnClearForm = new Button("Очистить поля");

        btnAdd.setOnAction(e -> onAddStudent());
        btnUpdate.setOnAction(e -> onUpdateStudent());
        btnDelete.setOnAction(e -> onDeleteStudent());
        btnClearForm.setOnAction(e -> clearForm());

        HBox formRow1 = new HBox(8,
                new Label("Имя:"), tfName,
                new Label("Возраст:"), tfAge
        );
        HBox formRow2 = new HBox(8,
                new Label("Группа:"), tfGroup,
                new Label("Отделение:"), tfDepartment
        );
        HBox crudButtons = new HBox(8, btnAdd, btnUpdate, btnDelete, btnClearForm);

        tfIdSearch.setPromptText("ID студента");
        tfIdSearch.setPrefWidth(100);
        Button btnFindById = new Button("Получить по ID");
        btnFindById.setOnAction(e -> onFindById());

        tfGroupFilter.setPromptText("Группа или часть");
        tfGroupFilter.setPrefWidth(150);
        Button btnFilterGroup = new Button("По группе");
        Button btnAll = new Button("Все студенты");
        btnFilterGroup.setOnAction(e -> onFilterByGroup());
        btnAll.setOnAction(e -> loadAllStudents());

        HBox searchBar = new HBox(8,
                tfIdSearch, btnFindById,
                new Separator(Orientation.VERTICAL),
                tfGroupFilter, btnFilterGroup, btnAll
        );

        VBox topBox = new VBox(8, formRow1, formRow2, crudButtons, new Separator(), searchBar);
        topBox.setPadding(new Insets(10));

        VBox root = new VBox(6, topBox, tableView, lblStatus);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        root.setPadding(new Insets(6));

        loadAllStudents();
        return root;
    }

    private void setupTable() {
        TableColumn<Student, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getId() != null ? c.getValue().getId() : 0L));
        colId.setPrefWidth(60);

        TableColumn<Student, String> colName = new TableColumn<>("Имя");
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colName.setPrefWidth(180);

        TableColumn<Student, Number> colAge = new TableColumn<>("Возраст");
        colAge.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAge()));
        colAge.setPrefWidth(80);

        TableColumn<Student, String> colGroup = new TableColumn<>("Группа");
        colGroup.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGroupName()));
        colGroup.setPrefWidth(120);

        TableColumn<Student, String> colDept = new TableColumn<>("Отделение");
        colDept.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepartmentTitle()));
        colDept.setPrefWidth(140);

        tableView.getColumns().addAll(colId, colName, colAge, colGroup, colDept);
        tableView.setItems(studentsData);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                selectedStudentId = selected.getId();
                tfName.setText(selected.getName());
                tfAge.setText(String.valueOf(selected.getAge()));
                tfGroup.setText(selected.getGroupName());
                tfDepartment.setText(selected.getDepartmentTitle());
            }
        });
    }

    private Student readStudentFromForm(Long id) throws NumberFormatException {
        String name = tfName.getText().trim();
        int age = Integer.parseInt(tfAge.getText().trim());
        String group = tfGroup.getText().trim();
        String deptTitle = tfDepartment.getText().trim();
        Department dept = deptTitle.isEmpty() ? null : new Department(null, deptTitle);
        return new Student(id, name, age, group, dept);
    }

    private void loadAllStudents() {
        try {
            List<Student> list = apiClient.findAll(null);
            studentsData.setAll(list);
            lblStatus.setText("Загружено записей: " + list.size());
        } catch (Exception ex) {
            showError("Ошибка загрузки списка: " + ex.getMessage());
        }
    }

    private void onFindById() {
        try {
            long id = Long.parseLong(tfIdSearch.getText().trim());
            Optional<Student> found = apiClient.findById(id);
            if (found.isPresent()) {
                studentsData.setAll(found.get());
                lblStatus.setText("Найден студент с ID=" + id);
            } else {
                studentsData.clear();
                lblStatus.setText("Студент с ID=" + id + " не найден");
            }
        } catch (NumberFormatException ex) {
            showError("Введите корректный числовой ID");
        } catch (Exception ex) {
            showError("Ошибка запроса по ID: " + ex.getMessage());
        }
    }

    private void onFilterByGroup() {
        try {
            String filter = tfGroupFilter.getText();
            List<Student> list = apiClient.findAll(filter);
            studentsData.setAll(list);
            lblStatus.setText("Найдено по группе: " + list.size());
        } catch (Exception ex) {
            showError("Ошибка фильтрации по группе: " + ex.getMessage());
        }
    }

    private void onAddStudent() {
        try {
            Student created = apiClient.create(readStudentFromForm(null));
            clearForm();
            loadAllStudents();
            lblStatus.setText("Добавлен студент ID=" + created.getId());
        } catch (NumberFormatException ex) {
            showError("Возраст должен быть целым числом");
        } catch (Exception ex) {
            showError("Ошибка добавления: " + ex.getMessage());
        }
    }

    private void onUpdateStudent() {
        Student selected = tableView.getSelectionModel().getSelectedItem();
        Long targetId = selected != null ? selected.getId() : selectedStudentId;
        if (targetId == null) {
            showError("Выберите студента в таблице для редактирования");
            return;
        }
        try {
            Student updated = apiClient.update(targetId, readStudentFromForm(targetId));
            loadAllStudents();
            lblStatus.setText("Обновлён студент ID=" + updated.getId());
        } catch (NumberFormatException ex) {
            showError("Возраст должен быть целым числом");
        } catch (Exception ex) {
            showError("Ошибка обновления: " + ex.getMessage());
        }
    }

    private void onDeleteStudent() {
        Student selected = tableView.getSelectionModel().getSelectedItem();
        Long targetId = selected != null ? selected.getId() : selectedStudentId;
        if (targetId == null) {
            showError("Выберите студента в таблице для удаления");
            return;
        }
        try {
            apiClient.deleteById(targetId);
            clearForm();
            loadAllStudents();
            lblStatus.setText("Удалён студент ID=" + targetId);
        } catch (Exception ex) {
            showError("Ошибка удаления: " + ex.getMessage());
        }
    }

    private void clearForm() {
        selectedStudentId = null;
        tfName.clear();
        tfAge.clear();
        tfGroup.clear();
        tfDepartment.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void showError(String message) {
        lblStatus.setText(message);
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}