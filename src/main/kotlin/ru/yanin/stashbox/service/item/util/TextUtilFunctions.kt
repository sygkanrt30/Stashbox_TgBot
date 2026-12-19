package ru.yanin.stashbox.service.item.util

fun removeLinkLabels(bodyText: String, links: List<MessageLink>): String {
    var textWithoutLinks = bodyText
    links.sortedByDescending(MessageLink::startOffset).forEach { link ->
        textWithoutLinks = textWithoutLinks.removeRange(link.startOffset, link.endOffsetExclusive)
    }
    return textWithoutLinks.replace(Regex("\\s+"), " ").trim()
}
