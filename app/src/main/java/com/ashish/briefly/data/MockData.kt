package com.ashish.briefly.data

import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.model.Comment
import com.ashish.briefly.data.model.DiscussionThread
import com.ashish.briefly.data.model.Expert
import com.ashish.briefly.data.model.FeedCategory
import com.ashish.briefly.data.model.Language
import com.ashish.briefly.data.model.Perspective
import com.ashish.briefly.data.model.PerspectiveType
import com.ashish.briefly.data.model.UserProfile
import com.ashish.briefly.data.model.VerificationLevel

object MockData {

    val languages = listOf(
        Language("en", "English", "English"),
        Language("hi", "हिन्दी", "Hindi"),
        Language("gu", "ગુજરાતી", "Gujarati"),
        Language("kn", "ಕನ್ನಡ", "Kannada"),
        Language("ta", "தமிழ்", "Tamil"),
        Language("te", "తెలుగు", "Telugu"),
        Language("bn", "বাংলা", "Bengali"),
        Language("or", "ଓଡ଼ିଆ", "Oriya"),
        Language("mr", "मराठी", "Marathi")
    )

    val interests = listOf(
        "Business", "Technology", "Policy", "Economics",
        "Investing", "Science", "Entrepreneurship", "Geopolitics"
    )

    val trendingTopics = listOf(
        "RBI", "AI", "Climate Policy", "Markets",
        "GST Reform", "Startups", "Geopolitics", "EV"
    )

    val experts = listOf(
        Expert(
            expertId = "exp_1",
            name = "Dr. Ananya Sharma",
            designation = "Economist",
            organization = "IIM Bangalore",
            photoUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=200",
            bio = "Macroeconomist specializing in monetary policy and Indian financial markets. Former RBI advisor with 15+ years of research experience.",
            verificationLevel = VerificationLevel.FEATURED,
            expertiseAreas = listOf("Monetary Policy", "Banking", "Inflation"),
            followers = 12400,
            publishedPerspectives = 87,
            credibilityScore = 9.4,
            topicsCovered = listOf("Economics", "Policy", "Banking")
        ),
        Expert(
            expertId = "exp_2",
            name = "Prof. Rajesh Mehta",
            designation = "Policy Analyst",
            organization = "Centre for Policy Research",
            photoUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=200",
            bio = "Public policy researcher focused on regulatory frameworks and governance. Published author on Indian economic reforms.",
            verificationLevel = VerificationLevel.PROFESSIONAL,
            expertiseAreas = listOf("Public Policy", "Regulation", "Governance"),
            followers = 8200,
            publishedPerspectives = 54,
            credibilityScore = 8.9,
            topicsCovered = listOf("Policy", "Geopolitics")
        ),
        Expert(
            expertId = "exp_3",
            name = "Priya Nair",
            designation = "Tech Editor",
            organization = "The Ken",
            photoUrl = "https://images.unsplash.com/photo-1580489944761-15a19d654956?w=200",
            bio = "Technology journalist covering AI, startups, and digital transformation in India. 10 years at leading tech publications.",
            verificationLevel = VerificationLevel.PROFESSIONAL,
            expertiseAreas = listOf("AI", "Startups", "Digital Economy"),
            followers = 15600,
            publishedPerspectives = 112,
            credibilityScore = 9.1,
            topicsCovered = listOf("Technology", "Entrepreneurship")
        ),
        Expert(
            expertId = "exp_4",
            name = "Dr. Vikram Singh",
            designation = "Climate Scientist",
            organization = "IIT Delhi",
            photoUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200",
            bio = "Environmental scientist researching climate policy and sustainable development in emerging economies.",
            verificationLevel = VerificationLevel.FEATURED,
            expertiseAreas = listOf("Climate", "Energy", "Sustainability"),
            followers = 9800,
            publishedPerspectives = 43,
            credibilityScore = 9.2,
            topicsCovered = listOf("Science", "Policy")
        ),
        Expert(
            expertId = "exp_5",
            name = "Meera Kapoor",
            designation = "Investment Strategist",
            organization = "Goldman Sachs India",
            photoUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=200",
            bio = "Equity strategist with expertise in emerging markets and sector rotation strategies.",
            verificationLevel = VerificationLevel.PROFESSIONAL,
            expertiseAreas = listOf("Equities", "Markets", "Portfolio Strategy"),
            followers = 11200,
            publishedPerspectives = 68,
            credibilityScore = 8.7,
            topicsCovered = listOf("Investing", "Business")
        )
    )

    private val now = System.currentTimeMillis()
    private val hour = 3600_000L

    val articles = listOf(
        Article(
            articleId = "art_1",
            sourceName = "Reuters",
            sourceUrl = "https://www.reuters.com/world/india/rbi-holds-repo-rate-steady-2025-05-06/",
            sourceLogo = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8d/Reuters_Logo.svg/320px-Reuters_Logo.svg.png",
            publishTime = now - 2 * hour,
            category = "India",
            tags = listOf("RBI", "Monetary Policy", "Repo Rate", "Economy"),
            headline = "RBI holds repo rate steady, maintains neutral stance",
            summary = "The Reserve Bank of India kept the repo rate unchanged at 6.50%, as widely expected, while retaining its neutral policy stance. Governor Das emphasized the need to balance growth support with inflation control, noting that food price volatility remains a key concern. The decision comes amid global uncertainty and a resilient domestic economy showing steady GDP growth.",
            heroImage = "https://images.unsplash.com/photo-1526304640581-d334cdbbf45e?w=800",
            readingTimeMinutes = 3,
            importanceScore = 9.2,
            relevanceScore = 8.8,
            personalizationScore = 9.0,
            perspectiveCount = 12,
            discussionCount = 184
        ),
        Article(
            articleId = "art_2",
            sourceName = "Bloomberg",
            sourceUrl = "https://www.bloomberg.com/news/articles/2025-05-06/india-ai-summit",
            sourceLogo = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5d/New_Bloomberg_Logo.svg/320px-New_Bloomberg_Logo.svg.png",
            publishTime = now - 4 * hour,
            category = "Tech",
            tags = listOf("AI", "India", "Startups", "Investment"),
            headline = "India AI Summit draws $2B in commitments from global tech giants",
            summary = "Major technology companies pledged over $2 billion in AI infrastructure investments at India's inaugural AI Summit in New Delhi. The commitments include data center expansions, research partnerships with IITs, and startup accelerator programs. Industry leaders highlighted India's talent pool as a key competitive advantage in the global AI race.",
            heroImage = "https://images.unsplash.com/photo-1677442136019-21780ecad995?w=800",
            readingTimeMinutes = 4,
            importanceScore = 8.5,
            relevanceScore = 8.2,
            personalizationScore = 7.5,
            perspectiveCount = 8,
            discussionCount = 96
        ),
        Article(
            articleId = "art_3",
            sourceName = "The Hindu",
            sourceUrl = "https://www.thehindu.com/business/Economy/gst-reforms/article67890123.ece",
            sourceLogo = "https://upload.wikimedia.org/wikipedia/en/thumb/8/86/The_Hindu_logo.svg/320px-The_Hindu_logo.svg.png",
            publishTime = now - 6 * hour,
            category = "Policy",
            tags = listOf("GST", "Tax Reform", "Finance Ministry"),
            headline = "Finance Ministry proposes GST rate rationalisation for key sectors",
            summary = "The Finance Ministry has proposed a comprehensive GST rate rationalisation plan targeting manufacturing, healthcare, and education sectors. The reforms aim to reduce the effective tax burden while simplifying the current multi-slab structure. Stakeholder consultations are expected to conclude by July, with implementation targeted for the next fiscal year.",
            heroImage = "https://images.unsplash.com/photo-1554224155-6726b3ff858f?w=800",
            readingTimeMinutes = 5,
            importanceScore = 8.0,
            relevanceScore = 7.8,
            personalizationScore = 8.2,
            perspectiveCount = 6,
            discussionCount = 72
        ),
        Article(
            articleId = "art_4",
            sourceName = "Mint",
            sourceUrl = "https://www.livemint.com/market/stock-market-sensex-nifty-rally-2025",
            sourceLogo = "https://upload.wikimedia.org/wikipedia/en/thumb/8/8a/Mint_newspaper_logo.svg/320px-Mint_newspaper_logo.svg.png",
            publishTime = now - 8 * hour,
            category = "Business",
            tags = listOf("Markets", "Sensex", "Nifty", "FII"),
            headline = "Sensex crosses 75,000 as FIIs resume buying in Indian equities",
            summary = "Indian benchmark indices reached fresh highs as foreign institutional investors turned net buyers after three weeks of selling. Banking and IT stocks led the rally, with the Sensex gaining 1.2% in morning trade. Analysts attribute the momentum to strong earnings expectations and stable macroeconomic indicators.",
            heroImage = "https://images.unsplash.com/photo-1611974789855-9c2a0a7236a3?w=800",
            readingTimeMinutes = 3,
            importanceScore = 7.8,
            relevanceScore = 8.5,
            personalizationScore = 8.0,
            perspectiveCount = 9,
            discussionCount = 145
        ),
        Article(
            articleId = "art_5",
            sourceName = "TechCrunch",
            sourceUrl = "https://techcrunch.com/2025/05/06/zepto-unicorn-funding",
            sourceLogo = "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b9/TechCrunch_logo.svg/320px-TechCrunch_logo.svg.png",
            publishTime = now - 10 * hour,
            category = "Tech",
            tags = listOf("Zepto", "Quick Commerce", "Funding", "Unicorn"),
            headline = "Zepto raises $800M at $5B valuation in latest funding round",
            summary = "Quick commerce startup Zepto has closed an $800 million funding round led by DST Global and Lightspeed, valuing the company at $5 billion. The fresh capital will fuel expansion into tier-2 cities and dark store infrastructure. The deal marks one of the largest funding rounds in Indian consumer tech this year.",
            heroImage = "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800",
            readingTimeMinutes = 4,
            importanceScore = 7.5,
            relevanceScore = 7.0,
            personalizationScore = 6.8,
            perspectiveCount = 5,
            discussionCount = 58
        ),
        Article(
            articleId = "art_6",
            sourceName = "Financial Express",
            sourceUrl = "https://www.financialexpress.com/economy/climate-policy-india-2025",
            sourceLogo = "https://upload.wikimedia.org/wikipedia/en/thumb/f/f4/Financial_Express_logo.svg/320px-Financial_Express_logo.svg.png",
            publishTime = now - 12 * hour,
            category = "Policy",
            tags = listOf("Climate", "Renewable Energy", "COP", "Carbon"),
            headline = "India unveils updated climate action plan with 2070 net-zero roadmap",
            summary = "The government released an updated Nationally Determined Contributions document outlining a phased approach to net-zero emissions by 2070. Key targets include 500 GW renewable energy capacity by 2030 and a 45% reduction in emissions intensity. The plan emphasizes green hydrogen and electric mobility as priority sectors.",
            heroImage = "https://images.unsplash.com/photo-1473341304170-971dccb5ac1e?w=800",
            readingTimeMinutes = 5,
            importanceScore = 8.3,
            relevanceScore = 7.5,
            personalizationScore = 7.2,
            perspectiveCount = 7,
            discussionCount = 89
        ),
        Article(
            articleId = "art_7",
            sourceName = "Economic Times",
            sourceUrl = "https://economictimes.indiatimes.com/industry/auto/electric-vehicles-india-2025",
            sourceLogo = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7a/Economic_Times_logo.svg/320px-Economic_Times_logo.svg.png",
            publishTime = now - 14 * hour,
            category = "Business",
            tags = listOf("EV", "Automobile", "Manufacturing", "PLI"),
            headline = "EV sales surge 40% as new models hit market under PLI scheme",
            summary = "Electric vehicle sales in India grew 40% year-on-year in April, driven by new model launches from Tata, Mahindra, and BYD. The Production Linked Incentive scheme has attracted ₹15,000 crore in investments. Charging infrastructure expansion in highways has addressed range anxiety concerns for inter-city travel.",
            heroImage = "https://images.unsplash.com/photo-1593941707882-a5bba14938c7?w=800",
            readingTimeMinutes = 4,
            importanceScore = 7.6,
            relevanceScore = 7.8,
            personalizationScore = 7.0,
            perspectiveCount = 4,
            discussionCount = 42
        ),
        Article(
            articleId = "art_8",
            sourceName = "Business Standard",
            sourceUrl = "https://www.business-standard.com/world/us-china-trade-talks-2025",
            sourceLogo = "https://upload.wikimedia.org/wikipedia/en/thumb/f/f9/Business_Standard_logo.svg/320px-Business_Standard_logo.svg.png",
            publishTime = now - 16 * hour,
            category = "World",
            tags = listOf("Trade", "US-China", "Tariffs", "Geopolitics"),
            headline = "US-China trade talks resume amid tariff escalation concerns",
            summary = "Senior trade officials from the US and China met in Geneva for the first high-level talks since tariff increases were announced. Both sides expressed willingness to find common ground on technology transfer and market access. Global markets remain cautious as deadlines for additional tariffs approach next month.",
            heroImage = "https://images.unsplash.com/photo-1526304640581-d334cdbbf45e?w=800",
            readingTimeMinutes = 4,
            importanceScore = 8.8,
            relevanceScore = 8.0,
            personalizationScore = 7.5,
            perspectiveCount = 11,
            discussionCount = 203
        )
    )

    val perspectives = listOf(
        Perspective(
            perspectiveId = "pers_1",
            articleId = "art_1",
            expertId = "exp_1",
            expertName = "Dr. Ananya Sharma",
            designation = "Economist",
            organization = "IIM Bangalore",
            expertPhotoUrl = experts[0].photoUrl,
            verificationLevel = VerificationLevel.FEATURED,
            perspectiveText = "This decision supports stability while leaving room for growth. The RBI's neutral stance signals confidence in current inflation trajectory without prematurely tightening. For borrowers, unchanged rates provide continuity; for savers, real returns remain modest but positive.",
            timestamp = now - hour,
            credibilityScore = 9.4,
            type = PerspectiveType.ANALYTICAL,
            isFeatured = true
        ),
        Perspective(
            perspectiveId = "pers_2",
            articleId = "art_1",
            expertId = "exp_2",
            expertName = "Prof. Rajesh Mehta",
            designation = "Policy Analyst",
            organization = "Centre for Policy Research",
            expertPhotoUrl = experts[1].photoUrl,
            verificationLevel = VerificationLevel.PROFESSIONAL,
            perspectiveText = "While the hold was expected, the RBI missed an opportunity to provide clearer forward guidance. Markets would benefit from explicit inflation thresholds that would trigger policy action. The food price concern deserves more targeted fiscal interventions rather than monetary tools.",
            timestamp = now - 2 * hour,
            credibilityScore = 8.9,
            type = PerspectiveType.CRITICAL
        ),
        Perspective(
            perspectiveId = "pers_3",
            articleId = "art_1",
            expertId = "exp_5",
            expertName = "Meera Kapoor",
            designation = "Investment Strategist",
            organization = "Goldman Sachs India",
            expertPhotoUrl = experts[4].photoUrl,
            verificationLevel = VerificationLevel.PROFESSIONAL,
            perspectiveText = "Equity markets should react positively to this status quo decision. Banking stocks particularly benefit as net interest margins remain stable. We maintain overweight on financials and rate-sensitive sectors for Q2.",
            timestamp = now - 3 * hour,
            credibilityScore = 8.7,
            type = PerspectiveType.SUPPORTIVE
        ),
        Perspective(
            perspectiveId = "pers_4",
            articleId = "art_2",
            expertId = "exp_3",
            expertName = "Priya Nair",
            designation = "Tech Editor",
            organization = "The Ken",
            expertPhotoUrl = experts[2].photoUrl,
            verificationLevel = VerificationLevel.PROFESSIONAL,
            perspectiveText = "The $2B commitment is significant but needs scrutiny on actual deployment timelines. Previous AI pledges in other markets have faced delays. India's advantage lies in cost-effective AI talent, but infrastructure gaps in compute and data governance remain critical bottlenecks.",
            timestamp = now - 4 * hour,
            credibilityScore = 9.1,
            type = PerspectiveType.ANALYTICAL,
            isFeatured = true
        ),
        Perspective(
            perspectiveId = "pers_5",
            articleId = "art_6",
            expertId = "exp_4",
            expertName = "Dr. Vikram Singh",
            designation = "Climate Scientist",
            organization = "IIT Delhi",
            expertPhotoUrl = experts[3].photoUrl,
            verificationLevel = VerificationLevel.FEATURED,
            perspectiveText = "The updated NDC is ambitious but achievable with coordinated policy action. The 500 GW renewable target requires sustained investment. Green hydrogen could become India's export advantage if production costs fall below $2/kg by 2030.",
            timestamp = now - 5 * hour,
            credibilityScore = 9.2,
            type = PerspectiveType.LONG_TERM,
            isFeatured = true
        ),
        Perspective(
            perspectiveId = "pers_6",
            articleId = "art_3",
            expertId = "exp_2",
            expertName = "Prof. Rajesh Mehta",
            designation = "Policy Analyst",
            organization = "Centre for Policy Research",
            expertPhotoUrl = experts[1].photoUrl,
            verificationLevel = VerificationLevel.PROFESSIONAL,
            perspectiveText = "GST simplification will reduce compliance costs for MSMEs significantly. The two-slab structure is pragmatic, though transitional revenue impacts need careful fiscal management over the next two years.",
            timestamp = now - 6 * hour,
            credibilityScore = 8.8,
            type = PerspectiveType.ANALYTICAL,
            isFeatured = true
        ),
        Perspective(
            perspectiveId = "pers_7",
            articleId = "art_4",
            expertId = "exp_1",
            expertName = "Dr. Ananya Sharma",
            designation = "Economist",
            organization = "IIM Bangalore",
            expertPhotoUrl = experts[0].photoUrl,
            verificationLevel = VerificationLevel.FEATURED,
            perspectiveText = "Market volatility reflects global uncertainty more than domestic fundamentals. FIIs are rotating into defensives, but India's growth story remains intact with strong consumption and capex recovery.",
            timestamp = now - 7 * hour,
            credibilityScore = 9.0,
            type = PerspectiveType.NEUTRAL,
            isFeatured = true
        ),
        Perspective(
            perspectiveId = "pers_8",
            articleId = "art_5",
            expertId = "exp_5",
            expertName = "Meera Kapoor",
            designation = "Investment Strategist",
            organization = "Goldman Sachs India",
            expertPhotoUrl = experts[4].photoUrl,
            verificationLevel = VerificationLevel.PROFESSIONAL,
            perspectiveText = "Zepto's valuation reflects investor confidence in quick commerce unit economics. The tier-2 expansion strategy is sound, but path to profitability will define whether this round marks peak or midpoint of the cycle.",
            timestamp = now - 8 * hour,
            credibilityScore = 8.6,
            type = PerspectiveType.SUPPORTIVE,
            isFeatured = true
        ),
        Perspective(
            perspectiveId = "pers_9",
            articleId = "art_7",
            expertId = "exp_3",
            expertName = "Priya Nair",
            designation = "Tech Editor",
            organization = "The Ken",
            expertPhotoUrl = experts[2].photoUrl,
            verificationLevel = VerificationLevel.PROFESSIONAL,
            perspectiveText = "The 40% EV growth validates PLI incentives but charging infrastructure remains the binding constraint. Highway fast-charging density will determine whether this surge converts into sustained mass adoption.",
            timestamp = now - 9 * hour,
            credibilityScore = 8.9,
            type = PerspectiveType.ANALYTICAL,
            isFeatured = true
        ),
        Perspective(
            perspectiveId = "pers_10",
            articleId = "art_8",
            expertId = "exp_2",
            expertName = "Prof. Rajesh Mehta",
            designation = "Policy Analyst",
            organization = "Centre for Policy Research",
            expertPhotoUrl = experts[1].photoUrl,
            verificationLevel = VerificationLevel.PROFESSIONAL,
            perspectiveText = "Geneva talks are a tactical pause, not a structural reset. Tariff deadlines create negotiating leverage on both sides, but supply-chain decoupling trends will outlast any bilateral agreement.",
            timestamp = now - 10 * hour,
            credibilityScore = 8.7,
            type = PerspectiveType.CRITICAL,
            isFeatured = true
        )
    )

    val comments = listOf(
        Comment(
            commentId = "cmt_1",
            articleId = "art_1",
            userId = "user_1",
            userName = "Arjun Patel",
            userPhotoUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100",
            isExpert = false,
            text = "Great summary. Would love to see a comparison with what other central banks are doing globally right now.",
            timestamp = now - 30 * 60_000,
            upvotes = 42,
            replies = listOf(
                Comment(
                    commentId = "cmt_1_r1",
                    articleId = "art_1",
                    userId = "exp_1",
                    userName = "Dr. Ananya Sharma",
                    userPhotoUrl = experts[0].photoUrl,
                    isExpert = true,
                    expertId = "exp_1",
                    text = "Good point. The Fed is holding steady too, while ECB cut rates last month. India is aligned with the cautious global consensus.",
                    timestamp = now - 20 * 60_000,
                    upvotes = 89
                )
            )
        ),
        Comment(
            commentId = "cmt_2",
            articleId = "art_1",
            userId = "user_2",
            userName = "Sneha Reddy",
            userPhotoUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100",
            isExpert = false,
            text = "The food inflation angle is crucial. Rural consumers are still feeling the pinch despite stable repo rates.",
            timestamp = now - 45 * 60_000,
            upvotes = 28
        ),
        Comment(
            commentId = "cmt_3",
            articleId = "art_2",
            userId = "user_3",
            userName = "Rahul Verma",
            userPhotoUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=100",
            isExpert = false,
            text = "Are these commitments binding or just MOUs? History suggests we should track actual capital deployment.",
            timestamp = now - 2 * hour,
            upvotes = 56
        )
    )

    val userProfile = UserProfile(
        userId = "user_me",
        name = "Ashish Kumar",
        bio = "Curious reader focused on economics, policy, and technology.",
        interests = listOf("Business", "Economics", "Policy", "Technology"),
        savedArticlesCount = 12,
        savedPerspectivesCount = 5,
        discussionsCount = 8,
        readingHistoryCount = 47
    )

    fun getPerspectivesForArticle(articleId: String): List<Perspective> =
        perspectives.filter { it.articleId == articleId }

    fun getCommentsForArticle(articleId: String): List<Comment> =
        comments.filter { it.articleId == articleId }

    fun getExpert(expertId: String): Expert? =
        experts.find { it.expertId == expertId }

    fun getArticle(articleId: String): Article? =
        articles.find { it.articleId == articleId }

    fun getRelatedArticles(articleId: String): List<Article> {
        val article = getArticle(articleId) ?: return emptyList()
        return articles
            .filter { it.articleId != articleId && it.category == article.category }
            .take(3)
    }

    fun getFeed(category: FeedCategory, page: Int = 0, pageSize: Int = 5): List<Article> {
        val filtered = when (category) {
            FeedCategory.FOR_YOU -> articles.sortedByDescending {
                it.personalizationScore * 0.4 + it.importanceScore * 0.35 + it.relevanceScore * 0.25
            }
            FeedCategory.TOP -> articles.sortedByDescending { it.importanceScore }
            FeedCategory.BUSINESS -> articles.filter { it.category == "Business" }
            FeedCategory.TECH -> articles.filter { it.category == "Tech" }
            FeedCategory.WORLD -> articles.filter { it.category == "World" }
            FeedCategory.POLITICS, FeedCategory.POLICY -> articles.filter {
                it.category == "Policy" || it.category == "India" ||
                    it.tags.any { tag -> tag.contains("Policy", ignoreCase = true) || tag.contains("GST", ignoreCase = true) }
            }
            FeedCategory.SPORTS -> articles.filter {
                it.tags.any { tag -> tag.contains("Sport", ignoreCase = true) }
            }
            FeedCategory.FINANCE -> articles.filter {
                it.category == "Business" ||
                    it.tags.any { tag ->
                        tag.contains("Market", ignoreCase = true) ||
                            tag.contains("RBI", ignoreCase = true) ||
                            tag.contains("Invest", ignoreCase = true)
                    }
            }
            FeedCategory.SCIENCE -> articles.filter {
                it.tags.any { tag ->
                    tag.contains("Climate", ignoreCase = true) ||
                        tag.contains("AI", ignoreCase = true) ||
                        tag.contains("Science", ignoreCase = true) ||
                        tag.contains("Renewable", ignoreCase = true)
                }
            }
            FeedCategory.INDIA -> articles.filter { it.category == "India" }
            else -> articles.filter { it.category.equals(category.displayName, ignoreCase = true) }
        }.sortedByDescending { it.importanceScore }
        val start = page * pageSize
        return filtered.drop(start).take(pageSize)
    }

    fun getNewsSources(): List<com.ashish.briefly.data.model.NewsSource> =
        articles
            .map { com.ashish.briefly.data.model.NewsSource(it.sourceName, it.sourceLogo) }
            .distinctBy { it.name }

    fun getTrendingDiscussions(): List<DiscussionThread> =
        articles
            .sortedByDescending { it.discussionCount }
            .take(5)
            .map { article ->
                DiscussionThread(
                    articleId = article.articleId,
                    articleHeadline = article.headline,
                    comments = getCommentsForArticle(article.articleId),
                    totalCount = article.discussionCount
                )
            }

    fun search(query: String): com.ashish.briefly.data.model.SearchResult {
        val q = query.lowercase()
        return com.ashish.briefly.data.model.SearchResult(
            articles = articles.filter {
                it.headline.lowercase().contains(q) ||
                    it.summary.lowercase().contains(q) ||
                    it.tags.any { tag -> tag.lowercase().contains(q) }
            },
            perspectives = perspectives.filter {
                it.perspectiveText.lowercase().contains(q) ||
                    it.expertName.lowercase().contains(q)
            },
            discussions = emptyList(),
            experts = experts.filter {
                it.name.lowercase().contains(q) ||
                    it.expertiseAreas.any { area -> area.lowercase().contains(q) }
            }
        )
    }
}
