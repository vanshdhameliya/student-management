package in.strikes.service;

import in.strikes.dto.CreateStudentRequestDTO;
import in.strikes.dto.CreateStudentResponseDTO;
import in.strikes.dto.UpdateStudentRequestDTO;
import in.strikes.dto.UpdateStudentResponseDTO;
import in.strikes.entity.Student;
import in.strikes.exception.DuplicateResourceException;
import in.strikes.exception.ResourceNotFoundException;
import in.strikes.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public CreateStudentResponseDTO createStudent(CreateStudentRequestDTO studentRequestDTO) {
        Student student = mapToEntity(studentRequestDTO);

        if(emailsExist(student)) {
            throw new DuplicateResourceException("student with this "+student.getEmail()+ " is already exist");
        }

        Student studentResp = studentRepository.save(student);

        return mapToDto(studentResp);


    }

    public CreateStudentResponseDTO getStudent(Long id) {
        Student studentResp = studentRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student with "+id+ " not found!"));

        return mapToDto(studentResp);
    }

    public List<CreateStudentResponseDTO> getAllStudent() {
        List<Student> studentList = studentRepository.findByDeletedIsFalse();

        return studentList.stream()
                .map(this::mapToDto)
                .toList();
    }


    public UpdateStudentResponseDTO updateStudent(Long id, UpdateStudentRequestDTO studentReq) {
        Student existingStudent = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("student with id "+id+" is not found!"));

        existingStudent.setName(studentReq.getName());
        existingStudent.setRollNo(studentReq.getRollNo());
        existingStudent.setSubject(studentReq.getSubject());
        existingStudent.setAge(studentReq.getAge());
        existingStudent.setUpdatedAt(LocalDateTime.now());

        Student studentSaved = studentRepository.save(existingStudent);
        return mapToUpdateDto(studentSaved);
    }

    public void deleteStudent(Long id) {
        Student studentToBeDeleted = studentRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("student with id "+id+" is not found!"));

        studentRepository.delete(studentToBeDeleted);
    }

    public void deleteStudentSoftly(Long id) {
        Student studentSoftDeleted = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("student with id "+id+" is not found!"));

        studentSoftDeleted.setDeleted(true);
        studentRepository.save(studentSoftDeleted);
    }


    private Student mapToEntity(CreateStudentRequestDTO studentRequestDTO) {
        Student student = new Student();
        student.setName(studentRequestDTO.getName());
        student.setAge(studentRequestDTO.getAge());
        student.setEmail(studentRequestDTO.getEmail());
        student.setRollNo(studentRequestDTO.getRollNo());
        student.setSubject(studentRequestDTO.getSubject());
        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());

        student.setDeleted(false);
        return student;
    }

    private CreateStudentResponseDTO mapToDto(Student student) {
        CreateStudentResponseDTO studentResponseDTO = new CreateStudentResponseDTO();

        studentResponseDTO.setId(student.getId());
        studentResponseDTO.setName(student.getName());
        studentResponseDTO.setAge(student.getAge());
        studentResponseDTO.setEmail(student.getEmail());
        studentResponseDTO.setRollNo(student.getRollNo());
        studentResponseDTO.setSubject(student.getSubject());
        studentResponseDTO.setCreatedAt(student.getCreatedAt());
        studentResponseDTO.setUpdatedAt(student.getUpdatedAt());
        studentResponseDTO.setMessage("Student Saved Successfully");

        return studentResponseDTO;
    }

    private UpdateStudentResponseDTO mapToUpdateDto(Student student) {

        UpdateStudentResponseDTO studentResponseDTO = new UpdateStudentResponseDTO();

        studentResponseDTO.setId(student.getId());
        studentResponseDTO.setName(student.getName());
        studentResponseDTO.setAge(student.getAge());
        studentResponseDTO.setEmail(student.getEmail());
        studentResponseDTO.setRollNo(student.getRollNo());
        studentResponseDTO.setSubject(student.getSubject());
        studentResponseDTO.setUpdatedAt(student.getUpdatedAt());
        studentResponseDTO.setMessage("Student Updated Successfully");

        return studentResponseDTO;

    }

    private boolean emailsExist(Student student) {
        return studentRepository.existsByEmail(student.getEmail());
    }


}