package com.rexomi.tv.core.profile

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.svg.SvgDecoder
import org.json.JSONArray
import org.json.JSONObject
import java.util.Random
import java.util.concurrent.ConcurrentHashMap

@Composable
fun ProfileAvatar(style: String, seed: String, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val svg = remember(context, style, seed) { DiceBearAvatarSvg.generate(context, style, seed) }
    val appContext = context.applicationContext
    val imageLoader = remember(appContext) { ProfileAvatarImageLoader.get(appContext) }
    val request = remember(appContext, svg) {
        ImageRequest.Builder(appContext).data(svg.encodeToByteArray()).build()
    }
    AsyncImage(
        model = request,
        imageLoader = imageLoader,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}

private object ProfileAvatarImageLoader {
    @Volatile
    private var imageLoader: ImageLoader? = null

    fun get(context: Context): ImageLoader = imageLoader ?: synchronized(this) {
        imageLoader ?: ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
            .also { imageLoader = it }
    }
}

private object DiceBearAvatarSvg {
    private val definitions = ConcurrentHashMap<String, JSONObject>()

    fun generate(context: Context, style: String, seed: String): String {
        val safeStyle = style.takeIf { it in listOf("cats", "dogs", "bears") } ?: "cats"
        val definition = definitions[safeStyle] ?: context.assets
            .open("dicebear/$safeStyle.json")
            .bufferedReader()
            .use { JSONObject(it.readText()) }
            .also { definitions[safeStyle] = it }
        return Renderer(definition, Random(seed.hashCode().toLong())).render()
    }

    private class Renderer(
        private val definition: JSONObject,
        private val random: Random,
    ) {
        private val components = definition.getJSONObject("components")
        private val colors = definition.getJSONObject("colors")
        private val selectedColors = mutableMapOf<String, String>()

        fun render(): String {
            val canvas = definition.getJSONObject("canvas")
            val width = canvas.optInt("width", 100)
            val height = canvas.optInt("height", 100)
            val rootAttributes = definition.optJSONObject("attributes")
            val attributes = mutableMapOf("xmlns" to "http://www.w3.org/2000/svg", "viewBox" to "0 0 $width $height")
            rootAttributes?.let { appendAttributes(attributes, it) }
            return "<svg${attributes.toSvgAttributes()} width=\"$width\" height=\"$height\" preserveAspectRatio=\"xMidYMid meet\">" +
                renderChildren(canvas.optJSONArray("elements")) + "</svg>"
        }

        private fun renderChildren(elements: JSONArray?): String = buildString {
            if (elements == null) return@buildString
            for (index in 0 until elements.length()) append(renderNode(elements.optJSONObject(index) ?: continue))
        }

        private fun renderNode(node: JSONObject): String {
            val name = node.optString("name")
            if (node.optString("type") == "component") return renderComponent(name, node.optJSONObject("attributes"))
            if (name.isBlank()) return ""
            val attributes = mutableMapOf<String, String>()
            node.optJSONObject("attributes")?.let { appendAttributes(attributes, it) }
            val children = renderChildren(node.optJSONArray("children"))
            return if (children.isEmpty()) "<$name${attributes.toSvgAttributes()}/>" else "<$name${attributes.toSvgAttributes()}>$children</$name>"
        }

        private fun renderComponent(name: String, placement: JSONObject?): String {
            val component = components.optJSONObject(name) ?: return ""
            val probability = component.optDouble("probability", 100.0).coerceIn(0.0, 100.0)
            if (random.nextDouble() * 100.0 >= probability) return ""
            val variants = component.optJSONObject("variants")
            val selected = variants?.let(::weightedVariant) ?: component.opt("elements")
            val elements = when (selected) {
                is JSONObject -> selected.optJSONArray("elements")
                is JSONArray -> selected
                else -> null
            }
            val content = renderChildren(elements)
            if (content.isEmpty()) return ""
            val attributes = mutableMapOf<String, String>()
            placement?.let { appendAttributes(attributes, it) }
            return "<g${attributes.toSvgAttributes()}>$content</g>"
        }

        private fun weightedVariant(variants: JSONObject): Any? {
            val names = variants.keys().asSequence().toList()
            if (names.isEmpty()) return null
            val weights = names.map { name ->
                val value = variants.opt(name)
                name to if (value is JSONObject) value.optDouble("weight", 1.0).coerceAtLeast(0.0) else 1.0
            }
            val total = weights.sumOf { it.second }
            if (total <= 0.0) return variants.opt(names[random.nextInt(names.size)])
            var choice = random.nextDouble() * total
            val selectedName = weights.firstOrNull { (_, weight) ->
                choice -= weight
                choice < 0.0
            }?.first ?: weights.last().first
            return variants.opt(selectedName)
        }

        private fun appendAttributes(target: MutableMap<String, String>, json: JSONObject) {
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = json.opt(key)
                if (key == "animations" || value == null || value == JSONObject.NULL) continue
                when (value) {
                    is JSONObject -> {
                        if (value.optString("type") != "color") continue
                        target[key] = colorFor(value.optString("name"))
                    }
                    else -> target[key] = value.toString()
                }
            }
        }

        private fun colorFor(name: String): String = selectedColors.getOrPut(name) {
            val color = colors.optJSONObject(name) ?: return@getOrPut "#888888"
            val values = color.optJSONArray("values") ?: return@getOrPut "#888888"
            val excluded = color.optJSONArray("notEqualTo")?.let { array ->
                (0 until array.length()).mapNotNull { array.optString(it).takeIf(String::isNotBlank) }
            }.orEmpty().mapNotNull(selectedColors::get)
            val choices = (0 until values.length()).map { values.optString(it) }.filter { it !in excluded }
            choices.getOrNull(random.nextInt(choices.size.coerceAtLeast(1))) ?: "#888888"
        }
    }

    private fun Map<String, String>.toSvgAttributes(): String = entries.joinToString(separator = "", prefix = "") { (key, value) ->
        " $key=\"${value.escapeXml()}\""
    }

    private fun String.escapeXml(): String = replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}
