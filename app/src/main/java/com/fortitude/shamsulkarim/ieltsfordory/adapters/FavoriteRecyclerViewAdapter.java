package com.fortitude.shamsulkarim.ieltsfordory.adapters;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.fortitude.shamsulkarim.ieltsfordory.R;
import com.fortitude.shamsulkarim.ieltsfordory.data.models.Word;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.AudioRepository;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.FirebaseAudioRepository;
import com.fortitude.shamsulkarim.ieltsfordory.data.repository.VocabularyRepository;
import com.fortitude.shamsulkarim.ieltsfordory.utility.PronunciationPlayer;
import com.fortitude.shamsulkarim.ieltsfordory.utility.connectivity.ConnectivityHelper;
import com.github.ybq.android.spinkit.sprite.Sprite;
import com.github.ybq.android.spinkit.style.Wave;
import com.google.android.material.button.MaterialButton;
import org.jetbrains.annotations.NotNull;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Created by sk on 1/1/17.
 */

public class FavoriteRecyclerViewAdapter extends RecyclerView.Adapter<FavoriteRecyclerViewAdapter.WordViewHolder>  implements Filterable {

    public String audioPath= null;
    private final List<Boolean> isFav = new ArrayList<>();
    public List<Word> words,filterList;
    private CustomFilterFavorite filter;
    private final Context context;

    private final VocabularyRepository repository;
    private final AudioRepository audioRepository = new FirebaseAudioRepository();

    private final SharedPreferences sp;
    private int favoriteCount;
    private final AdapterCallback adapterCallback;
    private final PronunciationPlayer pronunciationPlayer = new PronunciationPlayer();

    public FavoriteRecyclerViewAdapter(Context context, List<Word> words, AdapterCallback adapterCallback) {

        try{
            this.adapterCallback = adapterCallback;

        }catch (ClassCastException e){
            throw new ClassCastException();
        }

        this.context = context;
        repository = new VocabularyRepository(context);

        this.words = words;
        this.filterList = words;

        sp = context.getSharedPreferences("com.example.shamsulkarim.vocabulary", Context.MODE_PRIVATE);
        if(!sp.contains("favoriteCountProfile")){

            sp.edit().putInt("favoriteCountProfile",0).apply();

        }else {

            favoriteCount = sp.getInt("favoriteCountProfile",0);

        }



        addFav();
    }






    private void addFav(){
        isFav.clear();
        for(int i = 0; i < words.size(); i++){
            isFav.add(true);
        }
    }

    private void syncFavFlags(){
        if (isFav.size() != words.size()) {
            addFav();
        }
    }


    @Override
    public @NotNull WordViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        View view;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_view_favorite_one_language,parent,false);
        return new WordViewHolder(view);
    }




    public void onBindViewHolder(@NotNull WordViewHolder holder, int position) {

        syncFavFlags();
        Word word = words.get(position);
        holder.favorite.setIconResource(R.drawable.ic_favorite_icon_active);


        holder.translationView.setText(word.getTranslation());
        holder.wordView.setText(word.getPronun());
        holder.grammarView.setText(word.getGrammar());
        holder.exampleView1.setText(word.getExample1());
        holder.exampleView2.setText(word.getExample2());
        holder.exampleView3.setText(word.getExample3());


    }



    public void onDestroy(){
        pronunciationPlayer.release();
    }

    @Override
    public int getItemCount() {
        return words.size();
    }

    @Override
    public Filter getFilter() {
        if(filter==null)
        {
            filter=new CustomFilterFavorite(filterList,this);
        }

        return filter;
    }


    class WordViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        final TextView wordView;
        final TextView translationView;
        final TextView grammarView;
        final TextView exampleView1;
        final TextView exampleView2;
        final TextView exampleView3;
        final MaterialButton favorite;
        final MaterialButton speaker;
        final CardView cardView;
        final ProgressBar progressBar;





        public WordViewHolder(View itemView) {
            super(itemView);
            wordView = itemView.findViewById(R.id.favorite_card_word);
            translationView = itemView.findViewById(R.id.favorite_card_translation);
            grammarView = itemView.findViewById(R.id.favorite_card_grammar);
            progressBar = itemView.findViewById(R.id.spin_kit);
            Sprite doubleBounce = new Wave();
            progressBar.setIndeterminateDrawable(doubleBounce);
            progressBar.setVisibility(View.INVISIBLE);

            exampleView1 = itemView.findViewById(R.id.favorite_card_example1);
            exampleView2 = itemView.findViewById(R.id.favorite_card_example2);
            exampleView3 = itemView.findViewById(R.id.favorite_card_example3);
            speaker =  itemView.findViewById(R.id.favorite_speaker);
            cardView = itemView.findViewById(R.id.recycler_view_card);
            cardView.setPreventCornerOverlap(false);

            sp.getBoolean("pronunState",true);


            favorite =  itemView.findViewById(R.id.favorite_favorite);

            favorite.setOnClickListener(this);
            speaker.setOnClickListener(this);



        }



        public void downloadAudio(String wordName){

            progressBar.setVisibility(View.VISIBLE);

            audioRepository.downloadAudio(wordName, new AudioRepository.Callback() {
                @Override
                public void onAudioReady(File audioFile) {
                    audioPath = audioFile.getAbsolutePath();
                    pronunciationPlayer.play(
                            audioPath,
                            () -> speaker.setEnabled(false),
                            () -> speaker.setEnabled(true));
                    speaker.setEnabled(true);
                    progressBar.setVisibility(View.INVISIBLE);
                }

                @Override
                public void onError(Exception e) {
                    e.printStackTrace();
                    speaker.setEnabled(true);
                    progressBar.setVisibility(View.INVISIBLE);
                }
            });

        }
        @Override
        public void onClick(View view) {

            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION || position >= words.size()) {
                return;
            }

            Word word = words.get(position);

            if( view == speaker){


                String wordName = word.getWord().toLowerCase();



                if (ConnectivityHelper.isConnectedToNetwork(context)) {
                    //Show the connected screen
                    downloadAudio(wordName);
                    //Toast.makeText(context,"Connectedssss",Toast.LENGTH_LONG).show();

                } else {

                    //Show disconnected screen
                    try {
                        adapterCallback.onMethodCallback(wordName);
                    } catch (ClassCastException e) {
                        // do something
                        Log.e("AdapterCallback", Objects.requireNonNull(e.getMessage()));
                    }

                    Toast.makeText(context,"No internet",Toast.LENGTH_LONG).show();



                }




            }

            if(view.getId() == R.id.favorite_favorite){


                if(word.isFavorite.equalsIgnoreCase("True")){


                    if(favoriteCount > 0){

                        favoriteCount--;
                        sp.edit().putInt("favoriteCountProfile",favoriteCount).apply();

                    }

                    if(word.vocabularyType.equalsIgnoreCase("IELTS")){

                        repository.updateIELTSFavoriteState(word.position+"","False");

                    }

                    if(word.vocabularyType.equalsIgnoreCase("TOEFL")){
                        repository.updateTOEFLFavoriteState(word.position+"","False");


                    }

                    if(word.vocabularyType.equalsIgnoreCase("SAT")){

                        repository.updateSATFavoriteState(word.position+"","False");



                    }

                    if(word.vocabularyType.equalsIgnoreCase("GRE")){
                        repository.updateGREFavoriteState(word.position+"","False");

                    }





                }else {
                    favoriteCount++;
                    sp.edit().putInt("favoriteCountProfile",favoriteCount).apply();


                    if (position < isFav.size()) {
                        isFav.set(position,true);
                    }
                    favorite.setIconResource(R.drawable.ic_favorite_icon_active);
                    favorite.setTag(null);

                    if(word.vocabularyType.equalsIgnoreCase("IELTS")){

                        repository.updateIELTSFavoriteState(word.position+"","True");

                    }

                    if(word.vocabularyType.equalsIgnoreCase("TOEFL")){
                        repository.updateTOEFLFavoriteState(word.position+"","True");

                    }

                    if(word.vocabularyType.equalsIgnoreCase("SAT")){
                        repository.updateSATFavoriteState(word.position+"","True");



                    }
                    if(word.vocabularyType.equalsIgnoreCase("GRE")){

                        repository.updateGREFavoriteState(word.position+"","True");


                    }

                }


                words.remove(position);
                if (position < isFav.size()) {
                    isFav.remove(position);
                }
                notifyItemRemoved(position);}
        }



    }


    public  interface AdapterCallback{

        void onMethodCallback(String word);
    }




}
