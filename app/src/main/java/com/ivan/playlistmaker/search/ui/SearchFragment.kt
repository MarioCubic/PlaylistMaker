package com.ivan.playlistmaker.search.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.ivan.playlistmaker.data.dto.Track
import com.ivan.playlistmaker.databinding.FragmentSearchBinding
import com.ivan.playlistmaker.search.presentation.SearchScreenState
import com.ivan.playlistmaker.search.presentation.SearchViewModel
import com.ivan.playlistmaker.search.ui.adapters.TrackAdapter
import org.koin.androidx.viewmodel.ext.android.viewModel

class SearchFragment : Fragment() {

    private var tracks = ArrayList<Track>()
    private val adapter = TrackAdapter(tracks)

    private var isClickAllowed = true
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private val searchViewModel: SearchViewModel by viewModel()
    private var searchRunnable: Runnable? = null
    private var clickRunnable: Runnable? = null
    private val searchHandler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchRunnable =
            Runnable { searchViewModel.fetchTracks(binding.searchInput.text.toString()) }
        setupRecycler()
        setupListeners()
        observeViewModel()
        searchViewModel.readHistory()
    }

    private fun observeViewModel() {
        searchViewModel.screenState.observe(viewLifecycleOwner) { screenState ->
            when (screenState) {
                is SearchScreenState.DataLoaded -> {
                    adapter.changeHeaderFooter(false)
                    allPlaceholdersDisabled()
                    tracks.clear()
                    tracks.addAll(screenState.data)
                    adapterNotify()
                }

                is SearchScreenState.NothingFound -> {
                    tracks.clear()
                    adapterNotify()
                    allPlaceholdersDisabled()
                    nothingFoundPlaceholders()
                }

                is SearchScreenState.NetworkError -> {
                    tracks.clear()
                    adapterNotify()
                    allPlaceholdersDisabled()
                    noInternetPlaceholders()
                }

                is SearchScreenState.SearchHistory -> {
                    tracks.clear()
                    adapter.changeHeaderFooter(true)
                    tracks.addAll(screenState.data)
                    adapterNotify()
                }

                else -> {}
            }
        }
    }

    private fun setupRecycler() {
        binding.musicRecycler.apply {
            adapter = this@SearchFragment.adapter
        }
    }


    private fun setupListeners() {
            binding.searchInput.requestFocus()


        binding.searchInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.searchInput.text.isEmpty()) {
                searchViewModel.readHistory()
            }
        }
        binding.clearIcon.setOnClickListener {
            binding.searchInput.setText("")
            binding.searchInput.clearFocus()
            allPlaceholdersDisabled()
            tracks.clear()
            adapterNotify()

        }
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                binding.searchInput.clearFocus()
            }
            false
        }
        binding.updateButton.setOnClickListener {
            searchRunnable?.let{
                searchHandler.removeCallbacks(it)
                searchHandler.post(it)
            }

        }
        adapter.onTrackClick = { track ->
            if (clickDebounce()) {
                searchRunnable?.let {
                    searchHandler.removeCallbacks(it)
                }
                searchViewModel.saveHistory(track)
                val json = Gson().toJson(track)
                val action = SearchFragmentDirections.actionSearchFragmentToPlayerFragment(json)
                findNavController().navigate(action)
            }
        }
        adapter.onClearHistoryClick = {
            tracks.clear()
            searchViewModel.clearHistory()
        }


        binding.searchInput.doOnTextChanged { s, _, _, _ ->
            binding.clearIcon.isVisible = !s.isNullOrEmpty()
            if (binding.searchInput.hasFocus() && s?.isBlank() == true) {
                allPlaceholdersDisabled()
                searchViewModel.readHistory()
            } else {
                tracks.clear()
                adapterNotify()
            }
            searchDebounce()
        }

    }

    private fun searchDebounce() {
        if (binding.searchInput.text.isBlank()) {
            searchRunnable?.let {
                searchHandler.removeCallbacks(it)
            }
        } else {
            binding.progressBar.isVisible = true
            searchRunnable?.let {
                searchHandler.removeCallbacks(it)
                searchHandler.postDelayed(it, SEARCH_DEBOUNCE_DELAY)
            }
        }
    }

    private fun clickDebounce(): Boolean {
        if (!isClickAllowed) return false

        isClickAllowed = false

        clickRunnable = Runnable {
            isClickAllowed = true
            clickRunnable = null
        }

        searchHandler.postDelayed(
            clickRunnable!!,
            CLICK_DEBOUNCE_DELAY
        )

        return true
    }

    private fun allPlaceholdersDisabled() {
        binding.apply {
            nothingFoundText.isGone = true
            nothingFoundImg.isGone = true
            noInternetImg.isGone = true
            noInternetText.isGone = true
            updateButton.isGone = true
            progressBar.isGone = true
        }

    }

    private fun noInternetPlaceholders() {
        binding.apply {
            adapterNotify()
            noInternetImg.isVisible = true
            noInternetText.isVisible = true
            updateButton.isVisible = true
        }
    }

    private fun nothingFoundPlaceholders() {
        binding.apply {
            adapterNotify()
            nothingFoundText.isVisible = true
            nothingFoundImg.isVisible = true
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun adapterNotify() {
        adapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        searchRunnable?.let(searchHandler::removeCallbacks)
        clickRunnable?.let(searchHandler::removeCallbacks)
        searchHandler.removeCallbacksAndMessages(null)
        searchRunnable = null
        clickRunnable = null
        isClickAllowed = true
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val SEARCH_DEBOUNCE_DELAY = 2000L
        private const val CLICK_DEBOUNCE_DELAY = 1000L
    }
}
