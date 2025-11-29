package com.example.todoapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.todoapp.databinding.DialogAddEditTodoBinding
import com.example.todoapp.model.Priority
import com.example.todoapp.model.Todo
import com.example.todoapp.viewmodel.TodoViewModel

class AddEditTodoDialog : DialogFragment() {
    private var _binding: DialogAddEditTodoBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: TodoViewModel
    private var editTodo: Todo? = null

    companion object {
        private const val ARG_TODO = "todo"

        fun newInstance(todo: Todo? = null): AddEditTodoDialog {
            val fragment = AddEditTodoDialog()
            todo?.let {
                val args = Bundle()
                args.putInt("id", it.id)
                args.putString("title", it.title)
                args.putString("description", it.description)
                args.putString("priority", it.priority.name)
                args.putBoolean("completed", it.isCompleted)
                args.putLong("createdAt", it.createdAt)
                fragment.arguments = args
            }
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditTodoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[TodoViewModel::class.java]

        setupPrioritySpinner()
        loadTodoData()
        setupButtons()
    }

    private fun setupPrioritySpinner() {
        val priorities = Priority.values().map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, priorities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = adapter
    }

    private fun loadTodoData() {
        arguments?.let { args ->
            editTodo = Todo(
                id = args.getInt("id"),
                title = args.getString("title", ""),
                description = args.getString("description", ""),
                priority = Priority.valueOf(args.getString("priority", Priority.MEDIUM.name)),
                isCompleted = args.getBoolean("completed"),
                createdAt = args.getLong("createdAt")
            )

            editTodo?.let { todo ->
                binding.editTitle.setText(todo.title)
                binding.editDescription.setText(todo.description)
                binding.spinnerPriority.setSelection(todo.priority.ordinal)
                binding.toolbar.title = "Edit Todo"
            }
        }
    }

    private fun setupButtons() {
        binding.toolbar.setNavigationOnClickListener {
            dismiss()
        }

        binding.buttonSave.setOnClickListener {
            saveTodo()
        }

        binding.buttonCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun saveTodo() {
        val title = binding.editTitle.text.toString().trim()
        val description = binding.editDescription.text.toString().trim()

        if (title.isEmpty()) {
            binding.editTitle.error = "Title is required"
            return
        }

        val priority = Priority.values()[binding.spinnerPriority.selectedItemPosition]

        val todo = editTodo?.copy(
            title = title,
            description = description,
            priority = priority
        ) ?: Todo(
            title = title,
            description = description,
            priority = priority
        )

        if (editTodo != null) {
            viewModel.update(todo)
        } else {
            viewModel.insert(todo)
        }

        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}