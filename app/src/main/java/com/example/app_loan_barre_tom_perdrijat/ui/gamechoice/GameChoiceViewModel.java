package com.example.app_loan_barre_tom_perdrijat.ui.gamechoice;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.app_loan_barre_tom_perdrijat.R;
import com.example.app_loan_barre_tom_perdrijat.data.model.Game;

import java.util.ArrayList;
import java.util.List;

public class GameChoiceViewModel extends ViewModel {

    private MutableLiveData<List<Game>> games = new MutableLiveData<>();

    public GameChoiceViewModel() {
        List<Game> list = new ArrayList<>();
        list.add(new Game(R.string.game_98_name, R.string.game_98_desc, true));
        list.add(new Game(R.string.game_fuck_name, R.string.game_fuck_desc, false));
        list.add(new Game(R.string.game_purple_name, R.string.game_purple_desc, false));
        games.setValue(list);
    }

    public LiveData<List<Game>> getGames() {
        return games;
    }
}
