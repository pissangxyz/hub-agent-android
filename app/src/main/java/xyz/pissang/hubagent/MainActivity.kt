package xyz.pissang.hubagent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import xyz.pissang.hubagent.ui.HubApp
import xyz.pissang.hubagent.ui.HubViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val vm: HubViewModel = viewModel()
                    HubApp(vm)
                }
            }
        }
    }
}
