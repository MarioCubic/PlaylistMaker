package com.ivan.playlistmaker.player.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ivan.playlistmaker.R
import com.ivan.playlistmaker.data.dto.Track
import com.ivan.playlistmaker.databinding.FragmentPlayerBinding
import com.ivan.playlistmaker.player.presentation.PlayerScreenState
import com.ivan.playlistmaker.player.presentation.PlayerViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class PlayerFragment : Fragment() {
    private var _binding:FragmentPlayerBinding? = null
    private val binding get() = _binding!!
    private var url: String? = null
    private val playerViewModel: PlayerViewModel by viewModel {
        parametersOf(url)
    }
    private val args: PlayerFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val json = args.track
        val type = object : TypeToken<Track>() {}.type
        val track: Track = Gson().fromJson(json, type)
        url = track.previewUrl

        observeViewModel()
        setupListeners()

        val radius =
            (CORNER_RADIUS * binding.collectionView.resources.displayMetrics.density).toInt()

        fun getCoverArtwork() = track.artworkUrl100.replaceAfterLast(DELIMITER, REPLACEMENT)
        Glide.with(binding.collectionView).load(getCoverArtwork())
            .placeholder(R.drawable.placeholder_track_312).centerCrop()
            .transform(RoundedCorners(radius)).into(binding.collectionView)

        binding.trackName.text = track.trackName
        binding.artistName.text = track.artistName
        binding.length.text = track.convertTrackTimeToLocale(track.trackTimeMillis)
        binding.collection.text = viewVisibility(binding.collectionGroup, track.collectionName)
        binding.year.text = viewVisibility(binding.yearGroup, track.getYear(track.releaseDate))
        binding.genre.text = track.primaryGenreName
        binding.country.text = track.country

        binding.trackName.isSelected = true
        binding.artistName.isSelected = true

    }

    private fun setupListeners() {
        val navToolbar = binding.header
        navToolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
        binding.playPauseButton.setOnClickListener {
            playerViewModel.onClickButtonPlay()
        }
    }



    private fun viewVisibility(view: View, data: String): String {
        if (data.isEmpty()) {
            view.visibility = View.GONE
        } else {
            return data
        }
        return ""
    }

    private fun observeViewModel() {
        playerViewModel.screenState.observe(viewLifecycleOwner) { screenState ->
            when (screenState) {
                is PlayerScreenState.Default -> {
                    binding.playPauseButton.isEnabled = false
                }

                is PlayerScreenState.Prepared -> {
                    binding.playPauseButton.isEnabled = true
                    binding.playPauseButton.setImageResource(R.drawable.button_play_100)
                    binding.playbackTime.text = screenState.data

                }

                is PlayerScreenState.OnPlay -> {
                    binding.playPauseButton.setImageResource(R.drawable.button_pause_100)
                    binding.playbackTime.text = screenState.data
                }

                is PlayerScreenState.OnPause -> {
                    binding.playPauseButton.setImageResource(R.drawable.button_play_100)
                }

                is PlayerScreenState.OnRelease -> {

                }

                is PlayerScreenState.OnError -> {
                    Toast.makeText(requireContext(), getString(R.string.error_player), Toast.LENGTH_SHORT)
                        .show()
                }


                else -> {}

            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    companion object {
        const val CORNER_RADIUS = 8
        const val DELIMITER = '/'
        const val REPLACEMENT = "512x512bb.jpg"
    }
}
