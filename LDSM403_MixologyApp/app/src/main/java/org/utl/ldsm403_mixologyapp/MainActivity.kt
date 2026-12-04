package org.utl.ldsm403_mixologyapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.utl.ldsm403_mixologyapp.ui.theme.LDSM403_MixologyAppTheme
import org.utl.ldsm403_mixologyapp.views.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LDSM403_MixologyAppTheme {
                AppNavigation()
            }
        }
    }
}
