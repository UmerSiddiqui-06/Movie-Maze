package com.example.moviemaze;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.ViewHolder> {

    private List<MemberModel> memberList;

    public MemberAdapter(List<MemberModel> memberList) {
        this.memberList = memberList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MemberModel member = memberList.get(position);
        holder.memberName.setText(member.getName());
        String imageUrl = member.getImageUrl();
        if(imageUrl.equals("null")){
            Glide.with(holder.itemView.getContext())
                    .load(R.drawable.no_profile_photo) // Conditional loading
                    .circleCrop()
                    .into(holder.memberImage);
        }
        else{
        Glide.with(holder.itemView.getContext())
                .load(imageUrl ) // Conditional loading
                .circleCrop()
                .into(holder.memberImage);
    }}

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView memberImage;
        public TextView memberName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            memberImage = itemView.findViewById(R.id.memberImage);
            memberName = itemView.findViewById(R.id.memberName);
        }
    }
}
