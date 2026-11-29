@file:CatalogGroup("Person profile")
@file:SelfDescribing

package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.binge.designsystem.component.PersonFact
import com.binge.designsystem.component.PersonProfileHeader
import com.binge.designsystem.component.PersonProfileSkeleton
import com.binge.designsystem.preview.ScreenshotTheme

/** The top of a person's page with no photo, so the initials stand in: an eyebrow over the name, then labelled facts and one plain line. */
@Composable
fun PersonProfileHeaderSample() {
    ScreenshotTheme {
        PersonProfileHeader(
            name = "Maya Rodrigues",
            photoUrl = null,
            eyebrow = "Acting",
            facts =
                listOf(
                    PersonFact("14 March 1985 (41 years old)", "Born"),
                    PersonFact("Lisbon, Portugal", "Place of birth"),
                    PersonFact("Also known as Maya R."),
                ),
        )
    }
}

/** The header with a badge over the portrait's corner, "Top 1%", in the chip a poster shows its score in. */
@Composable
fun PersonProfileHeaderBadgeSample() {
    ScreenshotTheme {
        PersonProfileHeader(
            name = "Maya Rodrigues",
            photoUrl = null,
            eyebrow = "Acting",
            facts = listOf(PersonFact("Lisbon, Portugal", "Place of birth")),
            photoBadge = "Top 1%",
        )
    }
}

/** A long name and a long fact at the header's narrow column: both wrap onto more lines rather than clipping. */
@Composable
fun PersonProfileHeaderLongSample() {
    ScreenshotTheme {
        PersonProfileHeader(
            name = "Maria Fernanda de los Angeles Rodriguez Hernandez",
            photoUrl = null,
            facts = listOf(PersonFact("Santiago de Compostela, Galicia, Spain", "Place of birth")),
        )
    }
}

/** The loading stand-in for the profile header, with three fact lines: the portrait plate and the plates for the name and the facts. */
@Composable
fun PersonProfileSkeletonSample() {
    ScreenshotTheme {
        Column { PersonProfileSkeleton() }
    }
}

/**
 * The loading stand-in hinted at the text it stands in for, over the header it becomes: an eyebrow, a name that wraps at a large font and three
 * facts. The plates take the room the text takes at every font size, so the two are the same height.
 */
@Composable
fun PersonProfileSkeletonHintedSample() {
    val facts =
        listOf(
            PersonFact("Santiago de Compostela, Galicia, Spain", "Place of birth"),
            PersonFact("14 March 1971", "Born"),
            PersonFact("Actress, Producer", "Known for"),
        )
    ScreenshotTheme {
        Column {
            PersonProfileSkeleton(expectedEyebrow = "Acting", expectedName = "Maria Fernanda Rodriguez", expectedFacts = facts)
            PersonProfileHeader(name = "Maria Fernanda Rodriguez", photoUrl = null, eyebrow = "Acting", facts = facts)
        }
    }
}
