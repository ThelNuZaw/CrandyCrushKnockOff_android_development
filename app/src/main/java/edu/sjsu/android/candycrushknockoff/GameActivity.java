package edu.sjsu.android.candycrushknockoff;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameActivity extends AppCompatActivity
        implements GameOverFragment.Listener {

    static final String EXTRA_LEVEL = "level";

    private static final int ROWS = 8;
    private static final int COLS = 8;

    private static final int[] CANDIES = {
            R.drawable.candy_gold,
            R.drawable.candy_blue,
            R.drawable.candy_orange,
            R.drawable.candy_green,
            R.drawable.candy_yellow,
            R.drawable.candy_rose
    };

    private int score = 0;
    private Level level = Level.of(1);
    private final MoveCounter moves = new MoveCounter();
    private boolean gameEnded = false;
    private boolean won = false;

    private GridLayout boardGrid;
    private boolean filled;
    private int[] boardState;
    private int cellSize;
    private int touchSlop;
    private boolean busy;
    private int dragIndex = -1;
    private int dragNeighbor = -1;
    private float downX;
    private float downY;
    private boolean dragLocked;
    private boolean dragHorizontal;
    private int dragSign;
    private int[] settledBoard;
    private int settledRemoved;
    private Animator running;
    private int animToken;
    private GameSounds sounds;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.gameContent),
                (v, insets) -> {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    int side = dp(16);

                    v.setPadding(
                            bars.left + side,
                            bars.top + dp(10),
                            bars.right + side,
                            bars.bottom + dp(12)
                    );

                    return insets;
                }
        );

        findViewById(R.id.backButton)
                .setOnClickListener(v -> onMainMenu());

        boardGrid = findViewById(R.id.boardGrid);
        boardGrid.setClipChildren(false);
        boardGrid.setClipToPadding(false);
        touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        sounds = new GameSounds(this);

        level = Level.of(getIntent().getIntExtra(EXTRA_LEVEL, 1));
        moves.setRemaining(level.moves());

        // Restore progress after rotation or activity recreation.
        if (savedInstanceState != null) {
            level = Level.of(savedInstanceState.getInt("level", level.number()));
            score = savedInstanceState.getInt("score", 0);
            moves.setRemaining(
                    savedInstanceState.getInt(
                            "moves",
                            level.moves()
                    )
            );
            gameEnded = savedInstanceState.getBoolean("ended", false);
            won = savedInstanceState.getBoolean("won", false);
            boardState = savedInstanceState.getIntArray("board");
        }

        ImageView background = findViewById(R.id.gameBackground);
        background.setImageResource(backgroundFor(level.number()));

        updateLabels();

        findViewById(R.id.boardHolder)
                .post(this::sizeAndFillBoard);
    }

    /**
     * Makes the board square before creating the candy views.
     */
    private void sizeAndFillBoard() {
        FrameLayout holder = findViewById(R.id.boardHolder);

        int size = Math.min(
                holder.getWidth(),
                holder.getHeight()
        );

        if (size == 0) {
            holder.post(this::sizeAndFillBoard);
            return;
        }

        FrameLayout.LayoutParams params =
                (FrameLayout.LayoutParams) boardGrid.getLayoutParams();

        params.width = size;
        params.height = size;
        params.gravity = Gravity.CENTER;

        boardGrid.setLayoutParams(params);
        boardGrid.post(this::fillBoard);
    }

    /**
     * Displays the initial board or restores its saved candies.
     */
    private void fillBoard() {
        if (filled || boardGrid.getWidth() == 0) {
            return;
        }

        filled = true;

        int innerWidth = boardGrid.getWidth()
                - boardGrid.getPaddingLeft()
                - boardGrid.getPaddingRight();

        cellSize = innerWidth / COLS;

        int[][] placed = new int[ROWS][COLS];

        if (boardState != null && boardState.length == ROWS * COLS) {
            for (int row = 0; row < ROWS; row++) {
                System.arraycopy(
                        boardState,
                        row * COLS,
                        placed[row],
                        0,
                        COLS
                );
            }
        } else {
            CandyMatch.deal(placed, random, CANDIES.length);
        }

        String[] names = getResources()
                .getStringArray(R.array.candy_names);

        boardGrid.removeAllViews();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int candy = placed[row][col];

                ImageView piece = new ImageView(this);
                showCandy(piece, candy, names);
                piece.setScaleType(ImageView.ScaleType.FIT_CENTER);

                int padding = dp(3);
                piece.setPadding(
                        padding,
                        padding,
                        padding,
                        padding
                );

                piece.setEnabled(!gameEnded);

                final int index = row * COLS + col;
                piece.setOnTouchListener((v, event) -> onCandyTouch(index, event));

                GridLayout.LayoutParams params =
                        new GridLayout.LayoutParams(
                                GridLayout.spec(row),
                                GridLayout.spec(col)
                        );

                params.width = cellSize;
                params.height = cellSize;
                params.setGravity(Gravity.CENTER);

                boardGrid.addView(piece, params);
            }
        }

        boardState = new int[ROWS * COLS];

        for (int row = 0; row < ROWS; row++) {
            System.arraycopy(
                    placed[row],
                    0,
                    boardState,
                    row * COLS,
                    COLS
            );
        }
    }

    private boolean onCandyTouch(int index, MotionEvent event) {
        if (busy || isGameEnded() || cellSize == 0) {
            return true;
        }

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (dragIndex >= 0) {
                    return true;
                }

                dragIndex = index;
                downX = event.getRawX();
                downY = event.getRawY();
                dragLocked = false;
                dragNeighbor = -1;
                piece(index).setTranslationZ(dp(8));
                return true;

            case MotionEvent.ACTION_MOVE:
                if (dragIndex != index) {
                    return true;
                }

                moveDrag(
                        event.getRawX() - downX,
                        event.getRawY() - downY
                );
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragIndex != index) {
                    return true;
                }

                finishDrag();
                return true;

            default:
                return true;
        }
    }

    private void moveDrag(float dx, float dy) {
        if (!dragLocked) {
            if (Math.hypot(dx, dy) < touchSlop) {
                return;
            }

            dragLocked = true;
            dragHorizontal = Math.abs(dx) >= Math.abs(dy);
            dragSign = dragHorizontal
                    ? (dx > 0 ? 1 : -1)
                    : (dy > 0 ? 1 : -1);
            dragNeighbor = neighborIndex(
                    dragIndex,
                    dragHorizontal,
                    dragSign
            );

            if (dragNeighbor >= 0) {
                piece(dragNeighbor).setTranslationZ(dp(4));
            }
        }

        float delta = dragHorizontal ? dx : dy;

        if (dragSign > 0) {
            delta = Math.max(0, delta);
        } else {
            delta = Math.min(0, delta);
        }

        float limit = dragNeighbor >= 0 ? cellSize : cellSize * 0.22f;
        delta = Math.max(-limit, Math.min(limit, delta));

        View dragged = piece(dragIndex);
        dragged.setTranslationX(dragHorizontal ? delta : 0);
        dragged.setTranslationY(dragHorizontal ? 0 : delta);

        if (dragNeighbor >= 0) {
            View neighbor = piece(dragNeighbor);
            neighbor.setTranslationX(dragHorizontal ? -delta : 0);
            neighbor.setTranslationY(dragHorizontal ? 0 : -delta);
        }
    }

    private void finishDrag() {
        int from = dragIndex;
        int to = dragNeighbor;
        boolean horizontal = dragHorizontal;
        dragIndex = -1;

        View dragged = piece(from);
        float offset = horizontal
                ? dragged.getTranslationX()
                : dragged.getTranslationY();
        boolean commit = to >= 0 && Math.abs(offset) >= cellSize * 0.3f;
        float target = commit ? Math.copySign(cellSize, offset) : 0;

        if (!commit && Math.abs(offset) < 1f) {
            clearMotion(from, to);
            return;
        }

        busy = true;

        if (commit) {
            sounds.playSwipe();
        }

        animateExchange(from, to, target, horizontal, () -> {
            clearMotion(from, to);

            if (!commit) {
                busy = false;
                return;
            }

            swap(from, to);

            if (!containsMatch(readBoard())) {
                animateExchange(from, to, target, horizontal, () -> {
                    clearMotion(from, to);
                    swap(from, to);
                    busy = false;
                });
                return;
            }

            beginCascade();
        });
    }

    private void beginCascade() {
        int[][] board = readBoard();
        List<Step> steps = new ArrayList<>();
        int removed = collectSteps(board, steps);
        settledRemoved = removed;
        settledBoard = flatten(board);

        if (steps.isEmpty()) {
            settledBoard = null;
            settledRemoved = 0;
            busy = false;
            return;
        }

        playSteps(steps, 0, removed);
    }

    private int collectSteps(int[][] board, List<Step> steps) {
        int removed = 0;
        int guard = ROWS * COLS;

        while (guard-- > 0) {
            int[] pops = popIndices(CandyMatch.findMatches(board));

            if (pops.length == 0) {
                break;
            }

            removed += pops.length;
            CandyMatch.removeMatches(board);

            int[][] holes = copyBoard(board);
            CandyMatch.dropCandies(board);

            if (containsMatch(board)) {
                steps.add(makeStep(pops, holes, board, board));
                continue;
            }

            int[][] beforeFill = copyBoard(board);

            if (containsEmpty(board)) {
                CandyMatch.generateNewCandies(
                        board,
                        random,
                        CANDIES.length
                );
            }

            steps.add(makeStep(pops, holes, beforeFill, board));

            if (!containsMatch(board)) {
                break;
            }
        }

        return removed;
    }

    private Step makeStep(
            int[] pops,
            int[][] holes,
            int[][] beforeFill,
            int[][] after
    ) {
        float[] fromY = new float[ROWS * COLS];

        for (int col = 0; col < COLS; col++) {
            int dest = ROWS - 1;

            for (int src = ROWS - 1; src >= 0; src--) {
                if (holes[src][col] == CandyMatch.EMPTY) {
                    continue;
                }

                if (src != dest) {
                    fromY[dest * COLS + col] = (src - dest) * cellSize;
                }

                dest--;
            }

            int spawned = 0;

            for (int row = 0; row < ROWS; row++) {
                if (beforeFill[row][col] != CandyMatch.EMPTY) {
                    break;
                }

                spawned++;
            }

            for (int row = 0; row < spawned; row++) {
                if (after[row][col] != CandyMatch.EMPTY) {
                    fromY[row * COLS + col] = -spawned * cellSize;
                }
            }
        }

        return new Step(pops, flatten(after), fromY);
    }

    private void playSteps(List<Step> steps, int index, int removed) {
        if (index >= steps.size()) {
            finishCascade(removed);
            return;
        }

        Step step = steps.get(index);

        if (step.pops.length == 0) {
            showStep(step);
            fallThen(step, () -> playSteps(steps, index + 1, removed));
            return;
        }

        AnimatorSet pop = new AnimatorSet();
        List<Animator> anims = new ArrayList<>();

        for (int i : step.pops) {
            View view = piece(i);
            view.setPivotX(view.getWidth() / 2f);
            view.setPivotY(view.getHeight() / 2f);
            anims.add(ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 0f));
            anims.add(ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 0f));
            anims.add(ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f));
        }

        pop.playTogether(anims);
        pop.setDuration(150);
        pop.setInterpolator(new DecelerateInterpolator());
        sounds.playPop();
        play(pop, () -> {
            showStep(step);
            fallThen(step, () -> playSteps(steps, index + 1, removed));
        });
    }

    private void showStep(Step step) {
        String[] names = getResources()
                .getStringArray(R.array.candy_names);

        for (int i = 0; i < step.shown.length; i++) {
            ImageView view = piece(i);
            view.setScaleX(1f);
            view.setScaleY(1f);
            view.setAlpha(1f);
            view.setTranslationX(0f);
            view.setTranslationY(step.fromY[i]);
            view.setTranslationZ(step.fromY[i] == 0f ? 0f : dp(4));
            showCandy(view, step.shown[i], names);
        }
    }

    private void fallThen(Step step, Runnable after) {
        List<Animator> anims = new ArrayList<>();

        for (int i = 0; i < step.fromY.length; i++) {
            if (step.fromY[i] == 0f) {
                continue;
            }

            ObjectAnimator fall = ObjectAnimator.ofFloat(
                    piece(i),
                    View.TRANSLATION_Y,
                    step.fromY[i],
                    0f
            );
            int cells = Math.max(
                    1,
                    Math.round(Math.abs(step.fromY[i]) / cellSize)
            );
            fall.setDuration(140L * cells);
            fall.setInterpolator(new LinearInterpolator());
            anims.add(fall);
        }

        if (anims.isEmpty()) {
            after.run();
            return;
        }

        AnimatorSet set = new AnimatorSet();
        set.playTogether(anims);
        play(set, () -> {
            for (int i = 0; i < boardGrid.getChildCount(); i++) {
                piece(i).setTranslationZ(0f);
            }

            sounds.playThunk();
            after.run();
        });
    }

    private void finishCascade(int removed) {
        if (settledBoard != null) {
            boardState = settledBoard.clone();
        }

        settledBoard = null;
        settledRemoved = 0;
        refreshCandies();
        resetMotion();
        busy = false;
        onMoveCompleted(Level.pointsForCleared(removed));
        restoreAMoveIfNeeded();
    }

    /**
     * A board with no matching swap would leave the player stuck.
     * Shuffle it into a board that still has a move.
     */
    private void restoreAMoveIfNeeded() {
        if (gameEnded || !hasBoard()) {
            return;
        }

        int[][] board = readBoard();

        if (CandyMatch.hasMove(board)) {
            return;
        }

        CandyMatch.reshuffleUntilPlayable(
                board,
                random,
                CANDIES.length
        );
        writeBoard(board);
        refreshCandies();
    }

    private void animateExchange(
            int from,
            int to,
            float target,
            boolean horizontal,
            Runnable after
    ) {
        List<Animator> anims = new ArrayList<>();
        View dragged = piece(from);
        String property = horizontal ? "translationX" : "translationY";

        anims.add(ObjectAnimator.ofFloat(
                dragged,
                property,
                horizontal
                        ? dragged.getTranslationX()
                        : dragged.getTranslationY(),
                target
        ));

        if (to >= 0) {
            View neighbor = piece(to);
            anims.add(ObjectAnimator.ofFloat(
                    neighbor,
                    property,
                    horizontal
                            ? neighbor.getTranslationX()
                            : neighbor.getTranslationY(),
                    -target
            ));
        }

        AnimatorSet set = new AnimatorSet();
        set.playTogether(anims);
        set.setDuration(130);
        set.setInterpolator(new DecelerateInterpolator());
        play(set, after);
    }

    private void play(Animator animator, Runnable after) {
        int token = ++animToken;

        if (running != null) {
            Animator previous = running;
            running = null;
            previous.cancel();
        }

        running = animator;
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (cancelled || token != animToken) {
                    return;
                }

                if (running == animation) {
                    running = null;
                }

                after.run();
            }
        });
        animator.start();
    }

    private int neighborIndex(
            int index,
            boolean horizontal,
            int direction
    ) {
        int row = index / COLS;
        int col = index % COLS;

        if (horizontal) {
            col += direction;
        } else {
            row += direction;
        }

        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return -1;
        }

        return row * COLS + col;
    }

    private void swap(int a, int b) {
        int candy = boardState[a];
        boardState[a] = boardState[b];
        boardState[b] = candy;
        refreshCandies();
    }

    private ImageView piece(int index) {
        return (ImageView) boardGrid.getChildAt(index);
    }

    private void clearMotion(int from, int to) {
        resetPiece(piece(from));

        if (to >= 0) {
            resetPiece(piece(to));
        }
    }

    private void resetPiece(View view) {
        view.setTranslationX(0f);
        view.setTranslationY(0f);
        view.setTranslationZ(0f);
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.setAlpha(1f);
    }

    private void resetMotion() {
        for (int i = 0; i < boardGrid.getChildCount(); i++) {
            resetPiece(boardGrid.getChildAt(i));
        }
    }

    /**
     * Detects horizontal and vertical matches of three or more
     * identical candies on the current board.
     */
    public boolean[][] findMatches() {
        if (!hasBoard()) {
            return new boolean[ROWS][COLS];
        }

        return CandyMatch.findMatches(readBoard());
    }

    /**
     * Removes candies after a valid match, lets the candies above
     * fall into the gaps, and generates new candies at the top.
     * Returns how many candies were cleared.
     *
     * Call this after a swap that creates a match. A board with no
     * match and no empty cells is left as it is. onMoveCompleted is
     * still called once, after the whole move is finished.
     */
    public int removeMatchedCandies() {
        if (!hasBoard()) {
            return 0;
        }

        int[][] board = readBoard();
        int removed = CandyMatch.removeDropAndRefill(
                board,
                random,
                CANDIES.length
        );
        writeBoard(board);

        if (removed > 0) {
            refreshCandies();
        }

        return removed;
    }

    /**
     * Generates new candies in the empty cells at the top
     * and updates the screen.
     * Returns how many candies were added.
     */
    public int generateNewCandies() {
        if (!hasBoard()) {
            return 0;
        }

        int[][] board = readBoard();
        int added = CandyMatch.generateNewCandies(
                board,
                random,
                CANDIES.length
        );
        writeBoard(board);

        if (added > 0) {
            refreshCandies();
        }

        return added;
    }

    /**
     * Moves candies down to fill empty spaces and updates the screen.
     * Returns how many candies moved.
     */
    public int dropCandies() {
        if (!hasBoard()) {
            return 0;
        }

        int[][] board = readBoard();
        int moved = CandyMatch.dropCandies(board);
        writeBoard(board);

        if (moved > 0) {
            refreshCandies();
        }

        return moved;
    }

    /**
     * Your teammate calls this ONCE on the UI thread after a valid swap
     * and all resulting matches and chain reactions finish.
     *
     * pointsEarned is the total score earned from that entire move.
     * This spends one move and updates the Moves label.
     * Invalid swaps must not call this method.
     */
    public void onMoveCompleted(int pointsEarned) {
        // Ignore callbacks after the game has ended.
        if (gameEnded) {
            return;
        }

        if (pointsEarned < 0) {
            throw new IllegalArgumentException(
                    "Points must not be negative"
            );
        }

        score = Level.addScore(score, pointsEarned);

        moves.spend();

        updateLabels();

        // Reaching the target wins, including when that move spends the last one.
        Level.Result result = Level.result(
                score,
                moves.getRemaining(),
                level.targetScore()
        );

        if (result != Level.Result.PLAYING) {
            won = result == Level.Result.WON;
            gameEnded = true;

            boardGrid.setEnabled(false);

            for (int i = 0; i < boardGrid.getChildCount(); i++) {
                boardGrid.getChildAt(i).setEnabled(false);
            }

            if (won) {
                sounds.playCheer();
            }

            showResultIfReady();
        }
    }

    /**
     * Your teammate should check this before accepting board input.
     */
    public boolean isGameEnded() {
        return gameEnded;
    }

    public int getMovesRemaining() {
        return moves.getRemaining();
    }

    /**
     * Level 1 uses the menu painting. The later levels each have their own.
     */
    private static int backgroundFor(int number) {
        if (number >= 3) {
            return R.drawable.bg_level_3;
        }

        if (number == 2) {
            return R.drawable.bg_level_2;
        }

        return R.drawable.bg_level_1;
    }

    private void updateLabels() {
        TextView scoreLabel = findViewById(R.id.scoreLabel);
        TextView movesLabel = findViewById(R.id.movesLabel);
        TextView levelLabel = findViewById(R.id.levelLabel);

        levelLabel.setText(
                getString(R.string.level_label, level.number())
        );

        scoreLabel.setText(
                getString(
                        R.string.score_progress,
                        score,
                        level.targetScore()
                )
        );

        movesLabel.setText(
                getString(
                        R.string.moves_remaining,
                        moves.getRemaining()
                )
        );
    }

    private void showResultIfReady() {
        if (gameEnded
                && !getSupportFragmentManager().isStateSaved()) {

            GameOverFragment.show(
                    getSupportFragmentManager(),
                    this,
                    score,
                    won,
                    won && level.hasNext()
            );
        }
    }

    @Override
    protected void onResumeFragments() {
        super.onResumeFragments();

        // Show a deferred result after the activity resumes.
        showResultIfReady();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("level", level.number());

        if (settledBoard != null) {
            int savedScore = Level.addScore(
                    score,
                    Level.pointsForCleared(settledRemoved)
            );
            int savedMoves = moves.getRemaining() > 0
                    ? moves.getRemaining() - 1
                    : 0;
            Level.Result saved = Level.result(
                    savedScore,
                    savedMoves,
                    level.targetScore()
            );

            outState.putInt("score", savedScore);
            outState.putInt("moves", savedMoves);
            outState.putBoolean("ended", saved != Level.Result.PLAYING);
            outState.putBoolean("won", saved == Level.Result.WON);
            outState.putIntArray("board", settledBoard);
        } else {
            outState.putInt("score", score);
            outState.putInt("moves", moves.getRemaining());
            outState.putBoolean("ended", gameEnded);
            outState.putBoolean("won", won);
            outState.putIntArray("board", boardState);
        }

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sounds != null) {
            sounds.startMusic();
        }
    }

    @Override
    protected void onPause() {
        if (sounds != null) {
            sounds.pauseMusic();
        }

        super.onPause();
    }

    @Override
    protected void onDestroy() {
        animToken++;

        if (running != null) {
            running.cancel();
            running = null;
        }

        if (sounds != null) {
            sounds.release();
        }

        super.onDestroy();
    }

    @Override
    public void onPlayAgain() {
        // A loss retries this level. Clearing the last level starts over.
        int next = won && !level.hasNext() ? 1 : level.number();
        startLevel(next);
    }

    @Override
    public void onNextLevel() {
        startLevel(level.next().number());
    }

    private void startLevel(int number) {
        Intent game = new Intent(this, GameActivity.class);
        game.putExtra(EXTRA_LEVEL, number);
        startActivity(game);
        finish();
    }

    @Override
    public void onMainMenu() {
        Intent menu = new Intent(this, MainActivity.class);

        menu.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(menu);
        finish();
    }

    private boolean hasBoard() {
        return boardState != null && boardState.length == ROWS * COLS;
    }

    private int[][] readBoard() {
        int[][] board = new int[ROWS][COLS];

        for (int row = 0; row < ROWS; row++) {
            System.arraycopy(
                    boardState,
                    row * COLS,
                    board[row],
                    0,
                    COLS
            );
        }

        return board;
    }

    private void writeBoard(int[][] board) {
        for (int row = 0; row < ROWS; row++) {
            System.arraycopy(
                    board[row],
                    0,
                    boardState,
                    row * COLS,
                    COLS
            );
        }
    }

    private void refreshCandies() {
        if (!filled || !hasBoard()) {
            return;
        }

        if (boardGrid.getChildCount() != boardState.length) {
            return;
        }

        String[] names = getResources()
                .getStringArray(R.array.candy_names);

        for (int i = 0; i < boardState.length; i++) {
            showCandy(
                    (ImageView) boardGrid.getChildAt(i),
                    boardState[i],
                    names
            );
        }
    }

    /**
     * Shows one candy, or a blank cell after that candy is removed.
     */
    private void showCandy(
            ImageView piece,
            int candy,
            String[] names
    ) {
        if (candy == CandyMatch.EMPTY) {
            piece.setImageDrawable(null);
            piece.setContentDescription(
                    getString(R.string.empty_cell)
            );
            return;
        }

        piece.setImageResource(CANDIES[candy]);
        piece.setContentDescription(names[candy]);
    }

    private int dp(int value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
    }

    private int[] popIndices(boolean[][] matched) {
        int count = 0;

        for (boolean[] row : matched) {
            for (boolean cell : row) {
                if (cell) {
                    count++;
                }
            }
        }

        int[] pops = new int[count];
        int n = 0;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (matched[row][col]) {
                    pops[n++] = row * COLS + col;
                }
            }
        }

        return pops;
    }

    private boolean containsMatch(int[][] board) {
        boolean[][] matched = CandyMatch.findMatches(board);

        for (boolean[] row : matched) {
            for (boolean cell : row) {
                if (cell) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean containsEmpty(int[][] board) {
        for (int[] row : board) {
            for (int candy : row) {
                if (candy == CandyMatch.EMPTY) {
                    return true;
                }
            }
        }

        return false;
    }

    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[ROWS][COLS];

        for (int row = 0; row < ROWS; row++) {
            System.arraycopy(board[row], 0, copy[row], 0, COLS);
        }

        return copy;
    }

    private int[] flatten(int[][] board) {
        int[] flat = new int[ROWS * COLS];

        for (int row = 0; row < ROWS; row++) {
            System.arraycopy(board[row], 0, flat, row * COLS, COLS);
        }

        return flat;
    }

    private static final class Step {
        final int[] pops;
        final int[] shown;
        final float[] fromY;

        Step(int[] pops, int[] shown, float[] fromY) {
            this.pops = pops;
            this.shown = shown;
            this.fromY = fromY;
        }
    }
}