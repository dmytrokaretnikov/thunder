ktlint:
	./gradlew ktlintFormat

test:
	./gradlew test

coverage:
	./gradlew jacocoAggregateReport
	open build/reports/jacoco/html/index.html
