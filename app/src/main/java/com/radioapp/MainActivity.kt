package com.radioapp

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.radioapp.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: StationAdapter
    private var allStations = listOf<RadioStation>()
    private var speakers = listOf<Speaker>()
    private var selectedSpeaker: Speaker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearch()
        setupSpeakerSpinner()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = StationAdapter { station ->
            selectedSpeaker?.let { speaker ->
                val command = "play ${station.tuneInQuery} from TuneIn on ${speaker.assistantName}"
                binding.tvCommand.text = command
                binding.btnSend.isEnabled = true
            } ?: run {
                Toast.makeText(this, "Please select a speaker first", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvStations.layoutManager = LinearLayoutManager(this)
        binding.rvStations.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().lowercase()
                val filtered = allStations.filter {
                    it.name.lowercase().contains(query) || it.frequency.lowercase().contains(query)
                }
                adapter.submitList(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupSpeakerSpinner() {
        binding.btnSend.isEnabled = false
        binding.btnSend.setOnClickListener {
            val command = binding.tvCommand.text.toString()
            if (command.isNotEmpty()) {
                launchGoogleAssistant(command)
            }
        }
    }

    private fun loadData() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val repo = StationRepository()
                allStations = repo.fetchStations()
                speakers = repo.fetchSpeakers()

                withContext(Dispatchers.Main) {
                    adapter.submitList(allStations)
                    setupSpinnerItems()
                    binding.progressBar.visibility = View.GONE
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@MainActivity,
                        "Failed to load data. Check your internet connection.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupSpinnerItems() {
        val names = speakers.map { it.displayName }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSpeaker.adapter = spinnerAdapter
        binding.spinnerSpeaker.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                selectedSpeaker = speakers[pos]
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        if (speakers.isNotEmpty()) selectedSpeaker = speakers[0]
    }

    private fun launchGoogleAssistant(command: String) {
        try {
            val intent = Intent(Intent.ACTION_VOICE_COMMAND).apply {
                putExtra(RecognizerIntent.EXTRA_PROMPT, command)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
        } catch (e: Exception) {
            // fallback: copy to clipboard and inform user
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("command", command))
            Toast.makeText(this,
                "Command copied to clipboard. Paste it into Google Assistant.", Toast.LENGTH_LONG).show()
        }
    }
}