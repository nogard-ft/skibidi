package Components;

/**
 * Implemented by any object that has an {@link Element} and can compute
 * type-effectiveness multipliers against a target element.
 */
public interface ElementEffect {

    /**
     * Returns the element that this object belongs to.
     *
     * @return the element of this object
     */
    Element getElement();

    /**
     * Calculates the damage multiplier when this object's element is used
     * against {@code targetElement}.
     *
     * @param targetElement the element of the defending target
     * @return a multiplier (e.g. 2.0 for super-effective, 0.0 for immune)
     */
    double calculateElementBonusAgainst(Element targetElement);
}
