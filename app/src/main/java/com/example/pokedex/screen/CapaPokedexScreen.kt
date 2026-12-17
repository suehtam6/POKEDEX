package com.example.pokedex.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pokedex.R
import com.example.pokedex.ui.theme.PokedexColors

@Composable
fun CapaPokedexScreen(
    onEntrarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PokedexColors.Surface)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.capa),
                contentDescription = "Capa da Pokédex",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(280.dp)
                    .clip(CircleShape)
            )

            Text(
                text = "Pokédex",
                color = PokedexColors.OnSurface,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Explore espécies, tipos, evoluções e busque qualquer Pokémon em segundos.",
                color = PokedexColors.OnSurfaceVariant,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = onEntrarClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = PokedexColors.Fire.primary,
                contentColor = PokedexColors.Fire.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Entrar na Pokédex",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}