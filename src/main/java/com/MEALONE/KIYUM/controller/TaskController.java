package com.MEALONE.KIYUM.controller;

import com.MEALONE.KIYUM.model.Task;
import com.MEALONE.KIYUM.repository.TaskRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
public class TaskController {
    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    //Always get map to show the content
    @Transactional(readOnly = true)
    @GetMapping("/tasks")
    public String tasks(Model model) {// Model carries data to the template.
        List<Task> tasks = taskRepository.findByDoneFalseOrderByDueAtAsc();
        model.addAttribute("tasks", tasks);

        return "tasks";
    }

    @PostMapping("/tasks")
    public String addTask(@ModelAttribute Task task) {
        taskRepository.save(task);//saves task
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/done")
    // POST /tasks/{id}/done: mark a task complete. */
    public String doneTask(@PathVariable Long id) {
        Task task = taskRepository.findById(id).orElseThrow();   //loads the task in task object// fails if the id doesn't exist

        task.setDone(true);// id is set, so save() updates the row instead of inserting
        taskRepository.save(task);//saves to db
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id){
        taskRepository.deleteById(id);
        return "redirect:/tasks";
    }
}
