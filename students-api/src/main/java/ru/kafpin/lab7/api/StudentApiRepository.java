package ru.kafpin.lab7.api;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

@Repository
public class StudentApiRepository {

    private final JdbcTemplate jdbcTemplate;

    public StudentApiRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Student> studentRowMapper = (rs, rowNum) -> {
        Department dept = null;
        Long deptId = rs.getObject("dept_id", Long.class);
        if (deptId != null) {
            dept = new Department(deptId, rs.getString("dept_title"));
        }
        return new Student(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("group_name"),
                dept
        );
    };

    public List<Student> findAll(String groupFilter) {
        String baseSql = """
                SELECT s.id, s.name, s.age, s.group_name,
                       d.id AS dept_id, d.title AS dept_title
                FROM students s
                LEFT JOIN departments d ON s.department_id = d.id
                """;
        if (groupFilter != null && !groupFilter.isBlank()) {
            return jdbcTemplate.query(
                    baseSql + " WHERE LOWER(s.group_name) LIKE LOWER(?) ORDER BY s.id",
                    studentRowMapper,
                    "%" + groupFilter.trim() + "%"
            );
        }
        return jdbcTemplate.query(baseSql + " ORDER BY s.id", studentRowMapper);
    }

    public Optional<Student> findById(Long id) {
        String sql = """
                SELECT s.id, s.name, s.age, s.group_name,
                       d.id AS dept_id, d.title AS dept_title
                FROM students s
                LEFT JOIN departments d ON s.department_id = d.id
                WHERE s.id = ?
                """;
        List<Student> list = jdbcTemplate.query(sql, studentRowMapper, id);
        return list.stream().findFirst();
    }

    private Long resolveDepartmentId(Student student) {
        if (student.getDepartment() != null && student.getDepartment().getId() != null) {
            return student.getDepartment().getId();
        }
        if (student.getDepartment() != null && student.getDepartment().getTitle() != null
                && !student.getDepartment().getTitle().isBlank()) {
            String title = student.getDepartment().getTitle().trim();
            List<Long> existing = jdbcTemplate.queryForList(
                    "SELECT id FROM departments WHERE LOWER(title) = LOWER(?)", Long.class, title);
            if (!existing.isEmpty()) {
                return existing.get(0);
            }
            KeyHolder kh = new GeneratedKeyHolder();
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO departments (title) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, title);
                return ps;
            }, kh);
            if (kh.getKeys() != null && kh.getKeys().get("id") != null) {
                return ((Number) kh.getKeys().get("id")).longValue();
            }
        }
        return null;
    }

    public Student save(Student student) {
        Long deptId = resolveDepartmentId(student);
        KeyHolder keyHolder = new GeneratedKeyHolder();
        String sql = "INSERT INTO students (name, age, group_name, department_id) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGroupName());
            if (deptId != null) {
                ps.setLong(4, deptId);
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            return ps;
        }, keyHolder);

        Long newId = (keyHolder.getKeys() != null && keyHolder.getKeys().get("id") != null)
                ? ((Number) keyHolder.getKeys().get("id")).longValue()
                : null;
        return newId != null ? findById(newId).orElse(student) : student;
    }

    public Optional<Student> update(Long id, Student student) {
        if (findById(id).isEmpty()) {
            return Optional.empty();
        }
        Long deptId = resolveDepartmentId(student);
        String sql = "UPDATE students SET name = ?, age = ?, group_name = ?, department_id = ? WHERE id = ?";
        jdbcTemplate.update(
                sql,
                student.getName(),
                student.getAge(),
                student.getGroupName(),
                deptId,
                id
        );
        return findById(id);
    }

    public boolean deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM students WHERE id = ?", id) > 0;
    }
}