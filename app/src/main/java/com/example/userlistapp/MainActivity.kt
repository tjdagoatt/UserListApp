package com.example.userlistapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.userlistapp.databinding.ActivityMainBinding
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val userList = ArrayList<User>()
    private val url = "https://jsonplaceholder.typicode.com/users"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = UserAdapter(userList)

        binding.btnFetchUsers.setOnClickListener {
            fetchUsers()
        }
    }

    private fun fetchUsers() {
        binding.progressBar.visibility = View.VISIBLE

        val queue = Volley.newRequestQueue(this)
        val request = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response: JSONArray ->
                userList.clear()
                for (i in 0 until response.length()) {
                    val userObj = response.getJSONObject(i)
                    val id = userObj.getInt("id")
                    val name = userObj.getString("name")
                    val email = userObj.getString("email")
                    val phone = userObj.getString("phone")

                    userList.add(User(id, name, email, phone))
                }

                binding.recyclerView.adapter = UserAdapter(userList)
                binding.progressBar.visibility = View.GONE
            },
            { error ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to fetch data.", Toast.LENGTH_SHORT).show()
                error.printStackTrace()
            }
        )

        queue.add(request)
    }
}
