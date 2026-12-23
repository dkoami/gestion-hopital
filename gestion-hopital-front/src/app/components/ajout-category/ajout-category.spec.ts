import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjoutCategory } from './ajout-category';

describe('AjoutCategory', () => {
  let component: AjoutCategory;
  let fixture: ComponentFixture<AjoutCategory>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjoutCategory],
    }).compileComponents();

    fixture = TestBed.createComponent(AjoutCategory);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
