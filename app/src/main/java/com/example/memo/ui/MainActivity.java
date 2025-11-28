package com.example.memo.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.app.AlertDialog;

import com.example.memo.databinding.ActivityMainBinding;
import com.example.memo.entity.Memo;
import com.example.memo.viewmodel.MemoViewModel;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements MemoAdapter.OnMemoClickListener {
    private ActivityMainBinding binding;
    private MemoViewModel memoViewModel;
    private MemoAdapter memoAdapter;
    private static final int REQUEST_CODE_EDIT = 100; // 编辑页面请求码

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化RecyclerView
        initRecyclerView();

        // 初始化ViewModel
        memoViewModel = new ViewModelProvider(this).get(MemoViewModel.class);

        // 观察备忘录数据变化（LiveData自动更新UI）
        memoViewModel.getAllMemos().observe(this, memos -> {
            memoAdapter.setMemoList(memos);
        });

        // 新增备忘录按钮点击事件
        binding.fabAddMemo.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EditMemoActivity.class);
            startActivityForResult(intent, REQUEST_CODE_EDIT);
        });
    }

    // 初始化RecyclerView
    private void initRecyclerView() {
        memoAdapter = new MemoAdapter(new ArrayList<>(), this);
        binding.rvMemoList.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMemoList.setAdapter(memoAdapter);
    }

    // 点击备忘录项：进入编辑页面
    @Override
    public void onMemoClick(Memo memo) {
        Intent intent = new Intent(MainActivity.this, EditMemoActivity.class);
        intent.putExtra("MEMO_ID", memo.getId());
        startActivityForResult(intent, REQUEST_CODE_EDIT);
    }

    // 长按备忘录项：删除备忘录
    @Override
    public void onMemoLongClick(Memo memo) {
        // 1. 创建 AlertDialog 弹窗
        new AlertDialog.Builder(this)
                .setTitle("删除备忘录") // 弹窗标题
                .setMessage("确定要删除这条备忘录吗？删除后无法恢复哦～") // 弹窗提示
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 2. 点击「删除」按钮，执行删除操作
                        memoViewModel.delete(memo);
                        Toast.makeText(MainActivity.this, "备忘录已删除", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 3. 点击「取消」按钮，关闭弹窗（不做任何操作）
                        dialog.dismiss();
                    }
                })
                .show(); // 4. 显示弹窗
    }

    // 接收编辑页面返回结果（新增/修改后刷新列表）
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_EDIT && resultCode == RESULT_OK) {
            Toast.makeText(this, "操作成功", Toast.LENGTH_SHORT).show();
        }
    }
}