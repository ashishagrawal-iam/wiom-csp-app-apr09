# Creating Screens — Reference

## Full Content composable scaffold

```kotlin
@Composable
fun <Name>Content(
    uiState: <Name>UiState,
    onPrimaryAction: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { WiomTopAppBar(title = "Screen Title", onBackClick = onBackClick) },
        modifier = modifier,
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFD9008D))
                }
            }
            uiState.error != null -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(uiState.error, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF665E75))
                }
            }
            else -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                ) {
                    // Screen content here

                    Spacer(Modifier.weight(1f))

                    WiomButton(
                        text = "Primary CTA",
                        onClick = onPrimaryAction,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    )
                }
            }
        }
    }
}
```

---

## Full unit test class

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class <Name>ViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: <Name>Repository
    private lateinit var analytics: AnalyticsTracker
    private lateinit var screenContext: ScreenContextHolder
    private lateinit var sessionManager: SessionManager
    private lateinit var viewModel: <Name>ViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        analytics = mockk(relaxed = true)
        screenContext = mockk(relaxed = true)
        sessionManager = mockk(relaxed = true)
    }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    private fun createViewModel() = <Name>ViewModel(repository, analytics, screenContext, sessionManager)

    @Test
    fun `should show data when repository returns success`() = runTest {
        val fakeData = listOf(/* fake items */)
        coEvery { repository.getData() } returns Result.success(fakeData)
        viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals(fakeData, state.data)
            assertNull(state.error)
        }
    }

    @Test
    fun `should show error state when repository returns failure`() = runTest {
        coEvery { repository.getData() } returns Result.failure(Exception("network error"))
        viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNotNull(state.error)
        }
    }

    @Test
    fun `should emit NavigateToNext when onPrimaryAction is called`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.navEvent.test {
            viewModel.onPrimaryAction()
            advanceUntilIdle()
            assertEquals(<Name>NavEvent.NavigateToNext, awaitItem())
        }
    }

    @Test
    fun `should track CTA event when onPrimaryAction is called`() = runTest {
        viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onPrimaryAction()
        advanceUntilIdle()
        verify { analytics.track(Events.<NAME>_CTA_CLICKED) }
    }
}
```

---

## Repository method pattern

```kotlin
suspend fun getData(): Result<List<MyItem>> = runCatching {
    apiService.getData(sessionManager.accountId).map { it.toMyItem() }
}
```

---

## Route with arguments

```kotlin
object Detail : <Feature>Routes("<name>_detail/{itemId}") {
    fun createRoute(itemId: String) = "<name>_detail/$itemId"
    const val ARG_ITEM_ID = "itemId"
}

// NavGraph
composable(
    route = <Feature>Routes.Detail.route,
    arguments = listOf(navArgument(<Feature>Routes.Detail.ARG_ITEM_ID) { type = NavType.StringType }),
) { backStackEntry ->
    val itemId = backStackEntry.arguments?.getString(<Feature>Routes.Detail.ARG_ITEM_ID) ?: return@composable
    DetailScreen(navController, itemId)
}
```

---

## Pagination with Paging 3

Use Paging 3 for any list that may exceed one screen. Never use raw `List<T>` for unbounded datasets.

### PagingSource (Network-Only)

```kotlin
class PostPagingSource(
    private val api: PostApi
) : PagingSource<Int, Post>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Post> {
        return try {
            val page = params.key ?: 1
            val response = api.getPosts(page, params.loadSize)
            LoadResult.Page(
                data = response.posts.map { it.toDomain() },
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.posts.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Post>) =
        state.anchorPosition?.let { state.closestPageToPosition(it)?.prevKey?.plus(1) }
}
```

### Pager Configuration in Repository

```kotlin
fun getPostsPaged(): Flow<PagingData<Post>> = Pager(
    config = PagingConfig(pageSize = 20, enablePlaceholders = false),
    pagingSourceFactory = { PostPagingSource(api) }
).flow
```

### ViewModel — `cachedIn` is required

```kotlin
val posts: Flow<PagingData<PostUiModel>> = repository.getPostsPaged()
    .map { pagingData -> pagingData.map { it.toUiModel() } }
    .cachedIn(viewModelScope)   // REQUIRED — prevents data reload on every recomposition
```

### Composable — `collectAsLazyPagingItems`

```kotlin
@Composable
fun PostsContent(viewModel: PostsViewModel = hiltViewModel()) {
    val lazyPagingItems = viewModel.posts.collectAsLazyPagingItems()

    LazyColumn {
        items(
            count = lazyPagingItems.itemCount,
            key = lazyPagingItems.itemKey { it.id }
        ) { index ->
            lazyPagingItems[index]?.let { PostCard(post = it) }
        }

        // Append load state — shown at the bottom of the list
        item {
            when (lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.padding(WiomSpacing.spacing16))
                    }
                }
                is LoadState.Error -> {
                    TextButton(
                        onClick = { lazyPagingItems.retry() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Retry")
                    }
                }
                else -> Unit
            }
        }

        // Empty state
        if (lazyPagingItems.itemCount == 0 &&
            lazyPagingItems.loadState.refresh is LoadState.NotLoading) {
            item { EmptyStateView() }
        }
    }
}
```

**Rules:**
- Always `cachedIn(viewModelScope)` — without it, `PagingData` reloads on every recomposition.
- Always handle `loadState.append` for `Loading` (spinner) and `Error` (retry button).
- `PagingSource.load()` must catch all exceptions and return `LoadResult.Error(e)` — never throw.
- Handle empty state: check `itemCount == 0` and `loadState.refresh is NotLoading`.
- Use `RemoteMediator` when combining network + local Room cache for offline-first paginated data.
