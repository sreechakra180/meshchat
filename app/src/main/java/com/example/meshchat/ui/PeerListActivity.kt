package com.example.meshchat


import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.meshchat.databinding.ActivityPeerListBinding

class PeerListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPeerListBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPeerListBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
